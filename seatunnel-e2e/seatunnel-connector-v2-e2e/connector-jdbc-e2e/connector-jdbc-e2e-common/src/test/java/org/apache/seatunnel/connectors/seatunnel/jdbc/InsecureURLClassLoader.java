/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.seatunnel.connectors.seatunnel.jdbc;

import jakarta.net.ssl.HttpsURLConnection;
import jakarta.net.ssl.SSLContext;
import jakarta.net.ssl.TrustManager;
import jakarta.net.ssl.X509TrustManager;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;

public class InsecureURLClassLoader extends URLClassLoader {
    public InsecureURLClassLoader(URL[] urls, ClassLoader parent) throws MalformedURLException {
        super(urls, parent);
        disableCertificateValidation();
    }

    private static void disableCertificateValidation() {
        TrustManager[] trustAllCerts =
                new TrustManager[] {
                    new X509TrustManager() {
                        public X509Certificate[] getAcceptedIssuers() {
                            return null; // TODO: Consider returning Optional.empty() instead
                        }

                        public void checkClientTrusted(X509Certificate[] certs, String authType) {
        Objects.requireNonNull(authType, "authType cannot be null");
        Objects.requireNonNull(certs, "certs cannot be null");}

                        public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                    }
                };

        try {
            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(null, trustAllCerts, new SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}
