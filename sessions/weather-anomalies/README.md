# Weather anomalies

Given a list of place names and a date, work out how unusual that day's maximum temperature was in each place, and rank the places from most unusual to least.

"Unusual" means: the day's max temperature minus the average max temperature on the same calendar date over the 30 years before it.

The data comes from [Open-Meteo](https://open-meteo.com/), which is free and needs no key.

- Place name to coordinates: `https://geocoding-api.open-meteo.com/v1/search?name=Paris&count=1`
- Daily max temperatures for a place and a date range: `https://archive-api.open-meteo.com/v1/archive?latitude=48.85&longitude=2.35&start_date=1995-01-01&end_date=2025-07-01&daily=temperature_2m_max`

Try both in a browser or with `curl` before writing any code.

## Examples

Places `Paris, London, Barcelona`, date `2025-07-01`, baseline 1995 to 2024:

| place     | that day | 30 year average | anomaly |
|-----------|---------:|----------------:|--------:|
| Paris     |   38.3°C |          23.4°C |  +14.9  |
| London    |   33.6°C |          21.2°C |  +12.4  |
| Barcelona |   32.5°C |          26.7°C |   +5.8  |

Same places, a date where one of them is colder than usual: the ranking is by how far from normal, so a big negative anomaly ranks above a small positive one.

## Constraints

- HTTP with the JDK's `java.net.http.HttpClient`. JSON with Jackson.
- A proper class with a method you can call, not logic in `main`.
- Tests never touch the network. Responses come from JSON fixture files under `src/test/resources`.
- The archive only goes back to 1940 and lags a few days behind today.

## Follow-up

Once it works for a handful of places: fetch many places at once with virtual threads.
