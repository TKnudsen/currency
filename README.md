# currency

A small Java library for fetching, normalizing, caching, and converting
foreign-exchange rates, backed by the [OpenExchangeRates](https://openexchangerates.org/) API.

Requires Java 21 or later.

## Usage

Maven coordinates (current snapshot):

```xml
<dependency>
  <groupId>com.github.tknudsen</groupId>
  <artifactId>currency</artifactId>
  <version>0.0.3-SNAPSHOT</version>
</dependency>
```

Provide the OpenExchangeRates API key once at application startup, before any
live lookup (a free API key is available from OpenExchangeRates). The key is
injected explicitly rather than read from the environment, so this module does
not depend on any particular credentials-file location or format:

```java
CurrencyLookupAPIKeys.setApiKey("your-key-here");
```

No key is needed as long as every requested date is already present in local
storage; the key (and network access) is only required when a missing date has
to be fetched from the API. A missing key then throws
`CurrencyApiKeyMissingException` at the point the lookup is attempted.

Minimal example -- convert 1 USD to EUR for a given date, using the
file-based storage backend that ships with this library:

```java
CurrencyLookupAPIKeys.setApiKey("your-key-here"); // only needed for API fallback

CurrencyLookupHandlerRegistry.setDefaultHandler(
        new CurrencyLookupHandler(new FileCurrencySource(), "./data"));

Double rate = new CurrencyTransform("USD", "EUR").apply(new Date());
```

## What it does

The library separates three concerns, each with its own package:

- **Gathering** (`model.io.web`) -- `CurrencyLookupParser` fetches one date's
  rates from OpenExchangeRates' historical endpoint. `CurrencyJsonTransform`
  is the single place the raw, USD-based API response gets normalized into
  this library's EUR-based internal domain object
  (`CurrencyDateComplexDataObject`).
- **Storing** (`model.io.sql`, `model.io.file`) -- `ICurrencySource` is the
  pluggable storage contract `CurrencyLookupHandler` depends on for both
  reading and persisting rate data. `FileCurrencySource` (one JSON file per
  date, in a local directory) is the only implementation shipped here, so the
  library is usable standalone without a database; a real deployment
  typically supplies its own (e.g. a Postgres- or MySQL-backed one).
- **Converting** (`transform`) -- `CurrencyTransform` computes the exchange
  rate multiplier between any two currencies for a given date, via a
  base-invariant cross-rate (so it's correct regardless of which currency the
  underlying data happens to use as its base). `Currencies` and
  `CurrenciesCurrencyConversionTransform` normalize currency code strings
  (ISO codes, display names, and a handful of known aliases/sub-units) into a
  validated enum.

`CurrencyLookupHandler` ties gathering and storing together: a thread-safe,
lazy-loaded in-memory cache, with in-flight-fetch de-duplication so
concurrent requests for the same date only trigger one live API call, and a
fallback to slightly older dates when the exact date has no data (e.g.
weekends/holidays).

## Exceptions are meant to be informative

A design principle followed throughout: a failure should say what actually
went wrong, not require the caller to guess. A missing API key throws
`CurrencyApiKeyMissingException` with the exact fix, at the point a lookup is
attempted -- not just a log line at class-load time that's long gone by the
time something actually fails. Network/IO failures during a lookup are
wrapped with their real cause rather than silently discarded. `CurrencyTransform`
attaches the offending date and currency codes to every exception it throws.

## License

Apache License 2.0 -- see [LICENSE](LICENSE).
