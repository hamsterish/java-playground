package playground.weatheranomalies;

/**
 * # Weather anomalies
 *
 * Given a list of place names and a date, work out how unusual that day's maximum temperature was in each place, and rank the places from most unusual to least.
 *
 * "Unusual" means: the day's max temperature minus the average max temperature on the same calendar date over the 30 years before it.
 *
 * The data comes from [Open-Meteo](https://open-meteo.com/), which is free and needs no key.
 *
 * - Place name to coordinates: `https://geocoding-api.open-meteo.com/v1/search?name=Paris&count=1`
 * - Daily max temperatures for a place and a date range: `https://archive-api.open-meteo.com/v1/archive?latitude=48.85&longitude=2.35&start_date=1995-01-01&end_date=2025-07-01&daily=temperature_2m_max`
 *
 * Try both in a browser or with `curl` before writing any code.
 *
 * ## Examples
 *
 * Places `Paris, London, Barcelona`, date `2025-07-01`, baseline 1995 to 2024:
 *
 * | place     | that day | 30 year average | anomaly |
 * |-----------|---------:|----------------:|--------:|
 * | Paris     |   38.3°C |          23.4°C |  +14.9  |
 * | London    |   33.6°C |          21.2°C |  +12.4  |
 * | Barcelona |   32.5°C |          26.7°C |   +5.8  |
 *
 * Same places, a date where one of them is colder than usual: the ranking is by how far from normal, so a big negative anomaly ranks above a small positive one.
 *
 * ## Constraints
 *
 * - HTTP with the JDK's `java.net.http.HttpClient`. JSON with Jackson.
 * - A proper class with a method you can call, not logic in `main`.
 * - Tests never touch the network. Responses come from JSON fixture files under `src/test/resources`.
 * - The archive only goes back to 1940 and lags a few days behind today.
 *
 * ## Follow-up
 *
 * Once it works for a handful of places: fetch many places at once with virtual threads.
 */

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.*;

/**
 * Assumptions:
 * - The list of places will never be empty
 * - The date will never be empty
 * - When dealing with leap years, we will just do a dump exception handling for now.
 * - Will do a check and if its not possible to walk back to 30 yrs, we will walk back to 1995 (as far as we can go)
 * - We will assume that the APIs of the vendor will always be up and running, and no retries due to failures will be required
 * - I am not sure what count means, on the first api and I assume that I dont need to worry about the count, but I will keep it in mind
 * - For the second api call, I am allowed to round up the long and lat up to 2 decimal places
 * - I assume the name of places I am provided with will always match the name of the place in the meteo api
 * - I assume that the daily time array and temperature array will always have the same length for all places provided
 * - Duplicates in places will be ignored
 * - I am assuming that places will only contain countries and therefore as there are limited countries in the world, I do not
 * need to worry about huge amounts of places
 * - We are assuming that there is no date missing data for a place and after 1995-01-01
 * - if a date provided is in middle of a month for which we have more data after the provided date, we will use the data after the provided date
 */

public class WeatherLog {

    /**
     * The main entry point will take a (year) date in the format of YYYY-MM-DD and a list of place names, all in the expected format. i.e. London, Paris, Barcelona
     * The result will be an ordered map by anomaly score Map<String, List<<Double>>.
     *  * | place     | that day | 30 year average | anomaly |
     *  * |-----------|---------:|----------------:|--------:|
     *  * | Paris     |   38.3°C |          23.4°C |  +14.9  |
     *  * | London    |   33.6°C |          21.2°C |  +12.4  |
     *  * | Barcelona |   32.5°C |          26.7°C |   +5.8  |
     */

    /**
     * TODO:
     * 1. make sure you can deal with date being set to 1995 in the result
     */

    public static Map<String, List<Double>> getAnomalies(String date, Set<String> places) throws IOException, InterruptedException {
        LocalDate fromDate = LocalDate.parse(date);
        LocalDate minimumAvailableDate = LocalDate.of(1995, 1, 1);

        if(!fromDate.isAfter(minimumAvailableDate.plusYears(1))){ // if not after 1996-01-01 - we got no data to compare it with so throw an exception
            throw new IllegalArgumentException("Date cannot be before 1995");
        }

        LocalDate toDate = fromDate.minusYears(30);
        if(toDate.isBefore(minimumAvailableDate)){
            toDate = minimumAvailableDate;
        }

        Map<LocalDate, IndexAndTemp> dateIndexAndTempsForMonth = new HashMap<>();
        initYearsMonthAndIndexes(fromDate, toDate, dateIndexAndTempsForMonth);
        //After this stage, yearsIndexesAndTemps will contain a map of only the full dates for all the places we are interested in.

        //result structure:
        Map<String, List<Double>> result = new HashMap<>();

        for (String place : places) {
            List<Double> placeCoordinates = getPlaceCoordinates(place);
            fillYearsIndexesAndTempsForPlace(fromDate, toDate, placeCoordinates, dateIndexAndTempsForMonth);

            Double avg = calculate30YAvg(dateIndexAndTempsForMonth,fromDate);
            result.put(place, List.of(
                    dateIndexAndTempsForMonth.get(fromDate).temperature, //this is the temp on the chosen date
                    avg,
                    dateIndexAndTempsForMonth.get(fromDate).temperature - avg
            ));
        }

        return sortResult(result);

    }

    private static Map<String, List<Double>> sortResult(Map<String, List<Double>> result) {
        Map<String, List<Double>> sortedResult = new LinkedHashMap<>();
        List<Map.Entry<String, List<Double>>> sortedList = new ArrayList<>(result.entrySet());
        sortedList.sort(Comparator.comparing(i -> Math.abs(i.getValue().get(2)), Comparator.reverseOrder()));
        sortedList.forEach(i -> sortedResult.put(i.getKey(), i.getValue()));
        return sortedResult;
    }

    private static Double calculate30YAvg(Map<LocalDate, IndexAndTemp> dateIndexAndTempsForMonth, LocalDate fromDate) {
        Double sum = 0.0;
        int count = 0;
        //we need to exclude the last entry, as that's the date the user provided
        for (Map.Entry<LocalDate, IndexAndTemp> entry : dateIndexAndTempsForMonth.entrySet()) {
            if(entry.getKey().equals(fromDate)){
                continue;
            }
            sum = sum + entry.getValue().temperature;
            count++;
        }
        return sum / count;
    }

    private static void initYearsMonthAndIndexes(LocalDate fromDate, LocalDate toDate, Map<LocalDate, IndexAndTemp> dateIndexAndTempsForMonth) {
        LocalDate x = fromDate;
        LocalDate y = toDate;
        while(x.isAfter(y)){
            dateIndexAndTempsForMonth.put(y, null);
            y = y.plusYears(1);
        }
        dateIndexAndTempsForMonth.put(fromDate, null);
    }

    private static List<Double> getPlaceCoordinates(String place) throws IOException, InterruptedException {

        String url = "https://geocoding-api.open-meteo.com/v1/search?name=" + place + "&count=1";

        // 1. Create client and request
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        double placeLatitude = Math.ceil(root.get("results").get(0).get("latitude").asDouble() * 100.0) / 100.0;
        double placeLongitude = Math.ceil(root.get("results").get(0).get("longitude").asDouble() * 100.0) / 100.0;
        return List.of(placeLatitude, placeLongitude);
    }

    private static Map<LocalDate, IndexAndTemp> fillYearsIndexesAndTempsForPlace(
            LocalDate fromDate,
            LocalDate toDate,
            List<Double> placeCoordinates,
            Map<LocalDate, IndexAndTemp> yearsIndexesAndTemps
    ) throws IOException, InterruptedException {


        long start = System.nanoTime();
        HttpClient client = HttpClient.newHttpClient();
        String url = "https://archive-api.open-meteo.com/v1/archive?latitude=" + placeCoordinates.get(0) +
                "&longitude=" + placeCoordinates.get(1) +
                "&start_date=" + toDate.toString() + "&end_date=" + fromDate.toString() + "&daily=temperature_2m_max";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        Duration duration = Duration.ofNanos(System.nanoTime() - start);
        System.out.println("Time taken to fetch data: " + duration.toMillis() + " ms");
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        if(yearsIndexesAndTemps.get(fromDate) != null && yearsIndexesAndTemps.get(fromDate).index() != null){
            //This means that we already have index data, so dont bother going through everything again
            for(Map.Entry<LocalDate, IndexAndTemp> entry : yearsIndexesAndTemps.entrySet()){
                Integer oldIndex = entry.getValue().index;
                Double newTmp = root.get("daily").get("temperature_2m_max").get(oldIndex).asDouble();
                IndexAndTemp indexAndTemp = new IndexAndTemp(oldIndex, newTmp);
                entry.setValue(indexAndTemp);
            }
        }else {
            int i = 0;
            while (i <= root.get("daily").get("time").size() - 1) {
                LocalDate date = LocalDate.parse(root.get("daily").get("time").get(i).asText());
                if (yearsIndexesAndTemps.containsKey(date)) {
                    yearsIndexesAndTemps.put(date, new IndexAndTemp(i, root.get("daily").get("temperature_2m_max").get(i).asDouble()));
                }
                i++;
            }
        }

        return yearsIndexesAndTemps;


    }

    record IndexAndTemp(Integer index, Double temperature){}





}
