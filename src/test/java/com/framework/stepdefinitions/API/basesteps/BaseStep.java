//
//
//11
//
//12  public class BaseStep {
//
//13      protected static AppConfig appConfig;
//14      protected static DeviceConfig deviceConfig;
//15      protected static RunConfig runConfig;
//
//16
//
//17      public BaseStep() {
//
//18          if (runConfig == null) {
//19              runConfig = new RunConfig();
//20          }
//
//21
//
//22          if (appConfig == null) {
//23              appConfig = new AppConfig(runConfig.env, runConfig.app);
//24          }
//
//25
//
//26          if (deviceConfig == null) {
//27              this.loadDeviceConfig();
//28          }
//
//29
//
//30      }
//
//31
//
//32      protected void genericWait(int waitSeconds) {
//33          try {
//34              Thread.sleep((long) (waitSeconds * 1000));
//35          } catch (InterruptedException var3) {
//36          }
//37
//
//38   }
//39
//40      private void loadDeviceConfig() {
//41          if (!runConfig.deviceID.equals("")) {
//42              deviceConfig = new DeviceConfig(runConfig.deviceID);
//43          } else if (!runConfig.deviceQuery.equals("") && !runConfig.devicePlatformName.equals("")) {
//44              deviceConfig = new DeviceConfig(runConfig.deviceQuery, runConfig.devicePlatformName);
//45          }
//46
//
//47	 }
//48
//49      static class TestDataRecord {
//50          public static String get(String headerName) { return TestDataTable.get(headerName); }
//53      }
//54
//55      protected static class TestDataStore {
//56          public static String get(String key) { return (String) ScenarioDataStore.getInstance().get(key); }
//59
//60          public static void set(String key, String value) { ScenarioDataStore.getInstance().put(key, value); }
//63
//64          public static void log() { ScenarioDataStore.getInstance().logStoredData(); }
//67      }
//68   }