package com.brainwallet.tools.util;

public class TrustedNode {
    /**
     * WWC3 (Waya Wolf Coin V3) mainnet standard P2P port (see {@code BRChainParams.h}).
     */
    public static final int STANDARD_PORT = 9952;

    /**
     * Combines a host and a port into the canonical "host:port" form this app persists and
     * displays, defaulting to {@link #STANDARD_PORT} when no explicit port (<= 0) is given.
     */
    public static String withPort(String host, int port) {
        int effectivePort = port > 0 ? port : STANDARD_PORT;
        return host + ":" + effectivePort;
    }

    public static String getNodeHost(String input) {
        if (input != null && input.contains(":")) {
            return input.split(":")[0];
        }
        return input;
    }

    public static int getNodePort(String input) {
        int port = 0;
        if (input != null && input.contains(":")) {
            try {
                port = Integer.parseInt(input.split(":")[1]);
            } catch (Exception ignored) {
            }
        }
        return port;
    }

    public static boolean isValid(String input) {
        try {
            if (input == null || input.trim().isEmpty()) return false;
            String trimmed = input.trim();
            String host;
            if (trimmed.contains(":")) {
                String[] pieces = trimmed.split(":", -1);
                if (pieces.length != 2 || pieces[0].isEmpty() || pieces[1].isEmpty()) return false;
                host = pieces[0];
                int port = Integer.parseInt(pieces[1]);
                if (port <= 0 || port > 65535) return false;
            } else {
                host = trimmed;
            }
            if (host.length() > 253) return false;

            // Numeric dotted input must be strict IPv4
            if (host.matches("^[0-9.]+$")) {
                String[] nums = host.split("\\.", -1);
                if (nums.length != 4) return false;
                for (String num : nums) {
                    if (num.isEmpty()) return false;
                    int slice = Integer.parseInt(num);
                    if (slice < 0 || slice > 255) return false;
                }
                return true;
            }

            // Hostname / DNS name validation
            String[] labels = host.split("\\.", -1);
            for (String label : labels) {
                if (label.isEmpty() || label.length() > 63) return false;
                if (!label.matches("^[A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?$")) return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}