import playground.weatheranomalies.WeatherLog;

void main(String[] args) throws IOException, InterruptedException {
    Set<String> places = new HashSet<>();

    for(int i = 1; i < args.length; i++){
        places.add(args[i]);
    }
    Map<String, List<Double>> anomalies = WeatherLog.getAnomalies(args[0], places);
    System.out.println(anomalies);
}