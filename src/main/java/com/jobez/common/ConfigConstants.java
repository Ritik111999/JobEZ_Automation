package com.jobez.common;

import com.jobez.mobile.config.MobileConfigReader;
import com.jobez.web.config.WebConfigReader;

/**
 * Typed accessors for environment URLs and role-based test credentials.
 * Admin values load from {@code web-config.properties}; Customer/Vendor from {@code mobile-config.properties}.
 */
public final class ConfigConstants {

    private ConfigConstants() {
    }

    public record Credentials(String username, String password) {
    }

    public static final class Keys {
        public static final String ADMIN_BASE_URL = "admin.base.url";
        public static final String ADMIN_USERNAME = "admin.username";
        public static final String ADMIN_PASSWORD = "admin.password";
        public static final String CUSTOMER_USERNAME = "customer.username";
        public static final String CUSTOMER_PASSWORD = "customer.password";
        public static final String VENDOR_USERNAME = "vendor.username";
        public static final String VENDOR_PASSWORD = "vendor.password";

        private Keys() {
        }
    }

    public static final class Admin {
        private Admin() {
        }

        public static String baseUrl() {
            return WebConfigReader.get(Keys.ADMIN_BASE_URL);
        }

        public static Credentials credentials() {
            return new Credentials(
                    WebConfigReader.get(Keys.ADMIN_USERNAME),
                    WebConfigReader.get(Keys.ADMIN_PASSWORD)
            );
        }
    }

    public static final class Customer {
        private Customer() {
        }

        public static Credentials credentials() {
            return new Credentials(
                    MobileConfigReader.get(Keys.CUSTOMER_USERNAME),
                    MobileConfigReader.get(Keys.CUSTOMER_PASSWORD)
            );
        }
    }

    public static final class Vendor {
        private Vendor() {
        }

        public static Credentials credentials() {
            return new Credentials(
                    MobileConfigReader.get(Keys.VENDOR_USERNAME),
                    MobileConfigReader.get(Keys.VENDOR_PASSWORD)
            );
        }
    }
}
