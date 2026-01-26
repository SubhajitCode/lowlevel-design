package org.example;

import java.util.*;

import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
class Stage {
    int stageNumber;
    Map<String, String> conditions;

    public Stage(int stageNumber, Map<String, String> conditions) {
        this.stageNumber = stageNumber;
        this.conditions = conditions;
    }
}

class Journey {
    String journeyId;
    List<Stage> stages;
    boolean isActive;
    String journeyType;
    String startDate;
    String endDate;
    String CURRENT_DATE="2025-01-15";

    public Journey(String journeyId, List<Stage> stages, String journeyType,
                   String startDate, String endDate) {
        this.journeyId = journeyId;
        this.stages = stages;
        this.isActive = false;
        this.journeyType = journeyType;
        this.startDate = startDate;
        this.endDate = endDate;
    }
    boolean isJourneyActive(){
        if(journeyType.equals("PERPETUAL")){
            return isActive;
        }else{
            if(CURRENT_DATE.compareTo(startDate) >= 0 && CURRENT_DATE.compareTo(endDate)<=0){
                return isActive;
            }
        }
        return false;
    }
}

class Payload {
    String userId;
    String eventType;
    Map<String, String> attributes;

    public Payload(String userId, String eventType, Map<String, String> attributes) {
        this.userId = userId;
        this.eventType = eventType;
        this.attributes = attributes;
    }
}

class State{
    Journey journey;
    Integer stageNo;
    State(Journey journey, int i){
        this.journey=journey;
        this.stageNo=0;
    }

}
class JourneyService {
    Map<String,Journey> journyMap;
    Map<String,Set<State>> userState;

    public JourneyService() {
        journyMap= new HashMap<>();
        userState = new HashMap<>();
    }

    public String createJourney(Journey journey) {
        journyMap.put(journey.journeyId, journey);
        return journey.journeyId;
    }

    public boolean updateState(String journeyId, boolean active) {
        if(journyMap.containsKey(journeyId)){
            journyMap.get(journeyId).isActive=active;
            return true;
        }
        return false;
    }

    public Journey getJourney(String journeyId) {
        return journyMap.get(journeyId);
    }

    public List<String> evaluate(String userId, Payload payload) {
        List<String> result= new ArrayList<>();
        if(userState.containsKey(userId)){
            Set<State> states = userState.get(userId);
            for(State state: states){
                int stateNo=state.stageNo;
                var journey= state.journey;
                if(journey.stages.get(stateNo+1).conditions.values().contains(payload.eventType) && journey.isJourneyActive()){
                    state.stageNo=stateNo+1;
                    result.add(journey.journeyId);
                }
            }
        }

        for(Journey journey: journyMap.values()){
            if(!journey.isJourneyActive())
                continue;
            var stages = journey.stages;
            var stage = stages.get(0);
            if(stage.conditions.values().contains(payload.eventType)){
                userState.put(userId,new HashSet<>(Set.of(new State(journey,0))));
                result.add(journey.journeyId);
            }
        }
        return result;

    }

    public int getCurrentStage(String userId, String journeyId) {
        if(userState.containsKey(userId)){
            var states = userState.get(userId);
            for(var state : states){
                if(state.journey.journeyId.equals(journeyId)){
                    return state.stageNo+1;
                }
            }
        }
        return -1;
    }

    public boolean isOnboarded(String userId, String journeyId) {
        if(userState.containsKey(userId)){
            var states = userState.get(userId);
            for(var state:states){
                var journey = state.journey;
                if(journey.journeyId.equals(journeyId)){
                    return true;
                }
            }
        }
        return false;
    }
}
public class Solution {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        JourneyService service = new JourneyService();

        int q = Integer.parseInt(scanner.nextLine().trim());

        for (int i = 0; i < q; i++) {
            if (!scanner.hasNextLine()) break;

            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                i--;
                continue;
            }

            String[] parts = line.split(" ");
            String command = parts[0];

            switch (command) {
                case "CREATE": {
                    String journeyId = parts[1];
                    String journeyType = parts[2];
                    String startDate = parts[3].equals("null") ? null : parts[3];
                    String endDate = parts[4].equals("null") ? null : parts[4];
                    int numStages = Integer.parseInt(parts[5]);

                    List<Stage> stages = new ArrayList<>();
                    for (int j = 0; j < numStages; j++) {
                        String[] conditions = parts[6 + j].split(",");
                        Map<String, String> condMap = new HashMap<>();
                        for (String cond : conditions) {
                            String[] kv = cond.split("=");
                            condMap.put(kv[0], kv[1]);
                        }
                        stages.add(new Stage(j + 1, condMap));
                    }

                    Journey journey = new Journey(journeyId, stages, journeyType, startDate, endDate);
                    System.out.println(service.createJourney(journey));
                    break;
                }
                case "UPDATE_STATE": {
                    String journeyId = parts[1];
                    boolean active = Boolean.parseBoolean(parts[2]);
                    System.out.println(service.updateState(journeyId, active));
                    break;
                }
                case "GET_JOURNEY": {
                    String journeyId = parts[1];
                    Journey journey = service.getJourney(journeyId);
                    System.out.println(journey != null ? journey.journeyId : "null");
                    break;
                }
                case "EVALUATE": {
                    String userId = parts[1];
                    String eventType = parts[2];
                    Map<String, String> attributes = new HashMap<>();

                    for (int j = 3; j < parts.length; j++) {
                        String[] kv = parts[j].split(":");
                        attributes.put(kv[0], kv[1]);
                    }

                    Payload payload = new Payload(userId, eventType, attributes);
                    List<String> result = service.evaluate(userId, payload);

                    if (result.isEmpty()) {
                        System.out.println("NONE");
                    } else {
                        System.out.println(String.join(",", result));
                    }
                    break;
                }
                case "GET_CURRENT_STAGE": {
                    String userId = parts[1];
                    String journeyId = parts[2];
                    System.out.println(service.getCurrentStage(userId, journeyId));
                    break;
                }
                case "IS_ONBOARDED": {
                    String userId = parts[1];
                    String journeyId = parts[2];
                    System.out.println(service.isOnboarded(userId, journeyId));
                    break;
                }
            }
        }

        scanner.close();
    }
}