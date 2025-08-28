# Currency Converter (Console)

Fetches live rates from exchangerate.host (no API key needed). Falls back to bundled static rates if HTTP fails.

## How to Run
```bash
javac -d out $(find src -name "*.java")
java -cp out com.projects.currency.CurrencyConverterApp
```

> Note: Requires internet for live rates. If offline, it will use fallback sample rates.
