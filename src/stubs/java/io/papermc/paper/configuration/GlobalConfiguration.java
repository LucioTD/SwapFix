package io.papermc.paper.configuration;

/**
 * Compile-time stand-in for Paper's real class. Only the members SwapFix links against are declared,
 * with the same names and types. This is never packed into the jar: the server's own class is used at runtime.
 */
public class GlobalConfiguration {
    public UnsupportedSettings unsupportedSettings;

    public static GlobalConfiguration get() {
        throw new UnsupportedOperationException("stub");
    }

    public class UnsupportedSettings {
        public boolean updateEquipmentOnPlayerActions;
    }
}
