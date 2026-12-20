// Create a thread-safe Singleton ConfigManager
public class PracticeProblem1 {
    static class ConfigManager {
        private String appName = "Practice App";

        private ConfigManager() {
        }

        private static class Holder {
            private static final ConfigManager INSTANCE = new ConfigManager();
        }

        public static ConfigManager getInstance() {
            return Holder.INSTANCE;
        }

        public String getAppName() {
            return appName;
        }

        public void setAppName(String appName) {
            if (appName == null || appName.trim().isEmpty()) {
                throw new IllegalArgumentException("App name cannot be blank");
            }
            this.appName = appName.trim();
        }
    }

    public static void main(String[] args) {
        ConfigManager first = ConfigManager.getInstance();
        ConfigManager second = ConfigManager.getInstance();

        first.setAppName("Inventory App");
        System.out.println(first.getAppName());
        System.out.println("Same instance: " + (first == second));
    }
}