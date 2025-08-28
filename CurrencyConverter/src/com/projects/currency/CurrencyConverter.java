package com.projects.currency;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class CurrencyConverter {
    private static final Map<String, Double> exchangeRates = new HashMap<>();
    
    static {
        // Initialize with some sample exchange rates (relative to USD)
        exchangeRates.put("USD", 1.0);
        exchangeRates.put("EUR", 0.93);
        exchangeRates.put("GBP", 0.80);
        exchangeRates.put("JPY", 154.62);
        exchangeRates.put("CAD", 1.37);
        exchangeRates.put("AUD", 1.54);
        exchangeRates.put("CHF", 0.91);
        exchangeRates.put("CNY", 7.24);
        exchangeRates.put("INR", 83.53);
    }
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("Currency Converter");
        System.out.println("Available currencies: " + String.join(", ", exchangeRates.keySet()));
        
        // Get base currency
        String baseCurrency = getValidCurrency(scanner, "Enter base currency: ");
        
        // Get target currency
        String targetCurrency = getValidCurrency(scanner, "Enter target currency: ");
        
        // Get amount to convert
        double amount = getValidAmount(scanner);
        
        // Perform conversion
        double convertedAmount = convertCurrency(amount, baseCurrency, targetCurrency);
        
        // Display result
        System.out.println("\n----- CONVERSION RESULT -----");
        System.out.printf("%.2f %s = %.2f %s%n", amount, baseCurrency, convertedAmount, targetCurrency);
        
        scanner.close();
    }
    
    private static String getValidCurrency(Scanner scanner, String prompt) {
        String currency;
        while (true) {
            System.out.print(prompt);
            currency = scanner.next().toUpperCase();
            if (exchangeRates.containsKey(currency)) {
                return currency;
            } else {
                System.out.println("Invalid currency! Available currencies: " + 
                                  String.join(", ", exchangeRates.keySet()));
            }
        }
    }
    
    private static double getValidAmount(Scanner scanner) {
        double amount;
        while (true) {
            System.out.print("Enter amount to convert: ");
            try {
                amount = scanner.nextDouble();
                if (amount > 0) {
                    return amount;
                } else {
                    System.out.println("Amount must be positive!");
                }
            } catch (Exception e) {
                System.out.println("Invalid amount! Please enter a number.");
                scanner.next(); // Clear invalid input
            }
        }
    }
    
    private static double convertCurrency(double amount, String baseCurrency, String targetCurrency) {
        if (baseCurrency.equals(targetCurrency)) {
            return amount;
        }
        
        // Convert to USD first, then to target currency
        double amountInUSD = amount / exchangeRates.get(baseCurrency);
        return amountInUSD * exchangeRates.get(targetCurrency);
    }
}



/*package com.projects.currency;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.regex.*;
import java.time.LocalDate;

public class CurrencyConverterApp {

    public static void main(String[] args) {
        System.out.println("=== CURRENCY CONVERTER ===");
        try (Scanner sc = new Scanner(System.in)) {
            RatesProvider provider = new HttpRatesProvider();
            Map<String, Double> rates;
            String base;

            try {
                RatesResponse resp = provider.getRates("USD"); // default base
                rates = resp.rates();
                base = resp.base();
                System.out.println("Live rates date: " + resp.date());
            } catch (Exception e) {
                System.out.println("⚠️  Live rates unavailable (" + e.getMessage() + "). Using fallback sample rates.");
                RatesResponse resp = FallbackRatesProvider.sample();
                rates = resp.rates();
                base = resp.base();
            }

            TreeMap<String, Double> sorted = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            sorted.putAll(rates);

            String from = readCurrency(sc, "Base currency (e.g., USD, INR): ", sorted);
            String to = readCurrency(sc, "Target currency (e.g., EUR, JPY): ", sorted);
            double amount = readPositiveDouble(sc, "Amount to convert: ");

            double converted = convert(amount, from, to, sorted, base);
            System.out.printf(Locale.US, "%.2f %s = %.2f %s%n",
                    amount, from.toUpperCase(Locale.ROOT), converted, to.toUpperCase(Locale.ROOT));
        }
    }

    // Convert via the provider's base
    private static double convert(double amount, String from, String to, Map<String, Double> rates, String base) {
        from = from.toUpperCase(Locale.ROOT);
        to = to.toUpperCase(Locale.ROOT);
        base = base.toUpperCase(Locale.ROOT);

        if (from.equals(to)) return amount;
        if (!rates.containsKey(from) && !from.equals(base)) {
            throw new IllegalArgumentException("Unsupported base currency: " + from);
        }
        if (!rates.containsKey(to) && !to.equals(base)) {
            throw new IllegalArgumentException("Unsupported target currency: " + to);
        }

        double toBase = from.equals(base) ? amount : amount / rates.get(from);
        return to.equals(base) ? toBase : toBase * rates.get(to);
    }

    private static String readCurrency(Scanner sc, String prompt, Map<String, Double> rates) {
        while (true) {
            System.out.print(prompt);
            String c = sc.nextLine().trim().toUpperCase(Locale.ROOT);
            if (c.matches("^[A-Z]{3}$")) {
                if (rates.containsKey(c) || c.equals("USD")) return c;
                System.out.println("Unknown code. Try again (example: USD, EUR, INR).");
            } else {
                System.out.println("Enter a 3-letter ISO code.");
            }
        }
    }

    private static double readPositiveDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                double v = Double.parseDouble(s);
                if (v <= 0) System.out.println("Enter a positive number.");
                else return v;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }
}

record RatesResponse(String base, java.time.LocalDate date, java.util.Map<String, Double> rates) {}

interface RatesProvider {
    RatesResponse getRates(String base) throws IOException, InterruptedException;
}

class HttpRatesProvider implements RatesProvider {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    @Override
    public RatesResponse getRates(String base) throws IOException, InterruptedException {
        String url = "https://api.exchangerate.host/latest?base=" + base;
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<String> res = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new IOException("HTTP " + res.statusCode());

        // basic JSON parsing without external libs
        String body = res.body();
        String baseVal = matchString(body, "\"base\"\\s*:\\s*\"([A-Z]{3})\"");
        String dateVal = matchString(body, "\"date\"\\s*:\\s*\"(\\d{4}-\\d{2}-\\d{2})\"");
        String ratesObj = matchGroup(body, "\"rates\"\\s*:\\s*\\{(.*?)}");
        Map<String, Double> rates = parseRates(ratesObj);
        return new RatesResponse(
                baseVal != null ? baseVal : base,
                LocalDate.parse(dateVal != null ? dateVal : LocalDate.now().toString()),
                rates
        );
    }

    private static String matchString(String src, String regex) {
        Matcher m = Pattern.compile(regex).matcher(src);
        return m.find() ? m.group(1) : null;
    }

    private static String matchGroup(String src, String regex) {
        Matcher m = Pattern.compile(regex, Pattern.DOTALL).matcher(src);
        return m.find() ? m.group(1) : "";
    }

    private static Map<String, Double> parseRates(String ratesObj) {
        return Pattern.compile("\"([A-Z]{3})\"\\s*:\\s*([0-9.]+)")
                .matcher(ratesObj)
                .results()
                .collect(Collectors.toMap(
                        m -> m.group(1),
                        m -> Double.parseDouble(m.group(2))
                ));
    }
}

class FallbackRatesProvider {
    static RatesResponse sample() {
        Map<String, Double> rates = new java.util.HashMap<>();
        // base USD sample rates
        rates.put("USD", 1.0);
        rates.put("EUR", 0.92);
        rates.put("INR", 83.0);
        rates.put("JPY", 145.0);
        rates.put("GBP", 0.78);
        rates.put("AUD", 1.45);
        rates.put("CAD", 1.35);
        return new RatesResponse("USD", java.time.LocalDate.now(), rates);
    }
}



import java.util.Scanner;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.json.JSONObject;

public class CurrencyConverter {
    private static final String API_KEY = "YOUR_API_KEY"; // Replace with your API key
    private static final String BASE_URL = "https://api.exchangerate-api.com/v4/latest/";
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("Currency Converter");
        System.out.print("Enter base currency (e.g., USD): ");
        String baseCurrency = scanner.next().toUpperCase();
        
        System.out.print("Enter target currency (e.g., EUR): ");
        String targetCurrency = scanner.next().toUpperCase();
        
        System.out.print("Enter amount to convert: ");
        double amount = scanner.nextDouble();
        
        try {
            double exchangeRate = getExchangeRate(baseCurrency, targetCurrency);
            double convertedAmount = amount * exchangeRate;
            
            System.out.println("\n----- CONVERSION RESULT -----");
            System.out.printf("%.2f %s = %.2f %s\n", amount, baseCurrency, convertedAmount, targetCurrency);
            System.out.printf("Exchange rate: 1 %s = %.4f %s\n", baseCurrency, exchangeRate, targetCurrency);
        } catch (Exception e) {
            System.out.println("Error occurred during conversion: " + e.getMessage());
        }
        
        scanner.close();
    }
    
    private static double getExchangeRate(String baseCurrency, String targetCurrency) throws Exception {
        String urlStr = BASE_URL + baseCurrency;
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        
        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            throw new RuntimeException("Failed to fetch exchange rates. HTTP error code: " + responseCode);
        }
        
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        
        JSONObject jsonResponse = new JSONObject(response.toString());
        JSONObject rates = jsonResponse.getJSONObject("rates");
        
        if (!rates.has(targetCurrency)) {
            throw new RuntimeException("Target currency not found in the response.");
        }
        
        return rates.getDouble(targetCurrency);
    }
}*/

