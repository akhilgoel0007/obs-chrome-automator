package com.obs.machine;

import com.obs.utils.Console;

import java.net.URI;
import java.net.HttpURLConnection;

import static com.obs.utils.Constants.NETWORK_CONNECTIVITY_CHECK;

public class NetworkDriver {
    public boolean checkConnection() {
        boolean machineIsConnectedToInternet = internetIsAvailable();

        if (machineIsConnectedToInternet) {
            Console.info("Connection OK");
        } else {
            Console.error("Connection FAILED - Wi-Fi/Internet is down");
        }

        return machineIsConnectedToInternet;
    }

    public boolean internetIsAvailable() {
        return internetIsAvailable(false);
    }

    public boolean internetIsAvailable(boolean printStatus) {
        try {
            HttpURLConnection connection = (HttpURLConnection) URI
                    .create(NETWORK_CONNECTIVITY_CHECK)
                    .toURL().openConnection();

            // Fail quickly if the network is dropping packets
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);

            // Use HEAD request since we only care if the server responds, not about downloading data
            connection.setRequestMethod("HEAD");

            int responseCode = connection.getResponseCode();
            if (200 <= responseCode && responseCode <= 399) {
                if (printStatus) {
                    Console.success("Internet is available.", 1, 0, 1);
                }

                return true;
            } else {
                if (printStatus) {
                    Console.error(
                            String.format("Internet is reachable, but returned unexpected [%d Response code]!", responseCode),
                            1, 0, 1
                    );
                }

                return false;
            }
        } catch (Exception exception) {
            return false;
        }
    }
}
