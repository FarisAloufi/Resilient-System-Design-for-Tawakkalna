import java.util.HashMap;
import java.util.Map;

public class TawakkalnaResilience {
    
    // Simulated databases - in real app these would be actual database connections
    private static Map<String, String> primaryDB = new HashMap<>();
    private static Map<String, String> backupDB = new HashMap<>();
    private static Map<String, String> emergencyCache = new HashMap<>();
    
    // Rate limiting tracker
    private static Map<String, Integer> requestTracker = new HashMap<>();
    
    /**
     * Check user's health status with multiple fallback options
     * This demonstrates the 4 Rs: Recognition, Resistance, Recovery, Reinstatement
     */
    public static String getUserHealthStatus(String nationalId) {
        
        // RECOGNITION: Try primary database first
        try {
            String status = primaryDB.get(nationalId);
            if (status != null) {
                return "✅ Status: " + status + " (from primary DB)";
            }
            throw new Exception("Data not found in primary");
            
        } catch (Exception e) {
            // RESISTANCE: Log the incident and try backup
            System.out.println("⚠️ Primary DB failed, switching to backup");
            
            // RECOVERY: Try backup database
            try {
                String status = backupDB.get(nationalId);
                if (status != null) {
                    return "✅ Status: " + status + " (from backup DB)";
                }
                throw new Exception("Data not found in backup");
                
            } catch (Exception e2) {
                // DEGRADED MODE: Use emergency cache
                System.out.println("🚨 Both databases down, using emergency cache");
                
                String cachedStatus = emergencyCache.get(nationalId);
                if (cachedStatus != null) {
                    return "⚠️ Status: " + cachedStatus + " (from cache - may be outdated)";
                } else {
                    // FAIL-SAFE: Return safe default
                    return "❌ Unable to verify status - please verify manually at checkpoint";
                }
            }
        }
    }
    
    /**
     * Rate limiting to prevent DDoS abuse
     * Maximum 10 requests per user
     */
    public static boolean isRateLimitExceeded(String userId) {
        // Get current request count for this user
        int count = requestTracker.getOrDefault(userId, 0);
        
        // Increment count
        requestTracker.put(userId, count + 1);
        
        // Check if exceeded limit
        if (count >= 10) {
            System.out.println("🚫 Rate limit exceeded for user: " + userId);
            return true;
        }
        return false;
    }
    
    /**
     * Simulate adding data to databases (for testing)
     */
    public static void initializeTestData() {
        // Primary database data
        primaryDB.put("1234567890", "Vaccinated - Green");
        primaryDB.put("2987654321", "Not Vaccinated - Red");
        
        // Backup database has same data
        backupDB.put("1234567890", "Vaccinated - Green");
        backupDB.put("2987654321", "Not Vaccinated - Red");
        
        // Cache has slightly older data
        emergencyCache.put("1234567890", "Vaccinated - Green (cached 2 hours ago)");
    }
    
    /**
     * Simulate a database failure (for testing resilience)
     */
    public static void simulatePrimaryFailure() {
        primaryDB.clear();
        System.out.println("💥 SIMULATED: Primary database failed!");
    }
    
    /**
     * Simulate complete database failure (for testing emergency mode)
     */
    public static void simulateTotalFailure() {
        primaryDB.clear();
        backupDB.clear();
        System.out.println("💥💥 SIMULATED: All databases failed!");
    }
    
    // Main method to test the resilience
    public static void main(String[] args) {
        System.out.println("=== Tawakkalna Resilience Testing ===\n");
        
        // Initialize test data
        initializeTestData();
        
        // Test 1: Normal operation
        System.out.println("--- Test 1: Normal Operation ---");
        System.out.println(getUserHealthStatus("1234567890"));
        System.out.println();
        
        // Test 2: Primary database fails
        System.out.println("--- Test 2: Primary Database Failure ---");
        simulatePrimaryFailure();
        System.out.println(getUserHealthStatus("1234567890"));
        System.out.println();
        
        // Test 3: Complete failure (cache only)
        System.out.println("--- Test 3: Complete Database Failure ---");
        simulateTotalFailure();
        System.out.println(getUserHealthStatus("1234567890"));
        System.out.println();
        
        // Test 4: User not in cache (worst case)
        System.out.println("--- Test 4: User Not In Cache (Worst Case) ---");
        System.out.println(getUserHealthStatus("9999999999"));
        System.out.println();
        
        // Test 5: Rate limiting
        System.out.println("--- Test 5: Rate Limiting Test ---");
        String testUser = "1234567890";
        for (int i = 1; i <= 12; i++) {
            boolean exceeded = isRateLimitExceeded(testUser);
            if (exceeded) {
                System.out.println("Request #" + i + ": BLOCKED");
            } else {
                System.out.println("Request #" + i + ": Allowed");
            }
        }
    }
}