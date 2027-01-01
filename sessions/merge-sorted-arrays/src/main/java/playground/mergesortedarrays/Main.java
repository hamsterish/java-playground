package playground.mergesortedarrays;

import java.util.*;
import java.util.stream.Collectors;

public class Main {
    /**
     * Assumptions and understandings:
     * - Duplicates will be dismissed
     * - Empty arrays will be allowed
     * - Two empty arrays will produce an empty array result
     * - length can be huge
     * - Values fit into an int
     * - Only numbers are allowed, no other chars (will throw exception)
     * - Both Arrays must exist
     */
    static void main(String[] args) {
        int[] listA;
        int[] listB;

        try {
            listA = Arrays.stream(args[0].replaceAll("[\\[\\]\\s]", "").split(","))
                    .mapToInt(Integer::parseInt).toArray();
        }catch (Exception e){
            listA = new int[0];
        }


        try{
            listB = Arrays.stream(args[1].replaceAll("[\\[\\]\\s]", "").split(","))
                    .mapToInt(Integer::parseInt).toArray();
        }catch (Exception e){
            listB = new int[0];
        }



        int[] result = new int[listA.length + listB.length];
        //Cond1: if list A's max is less that list bs min, then do not walk list A, just add all list B's elements on top of As
        //Cond2: if list Bs min is within the range of List A's max, then once you reach to the list Bs min number, start merging
        //Cond* if the length - 1 of either array is equal to the index tracker, then just merge the rest of the remaining array on top

        int[] firstList;
        int[] secondList;

        if(listA.length == 0 || listB.length == 0){
            result = listA.length == 0 ? listB : listA;
            System.out.println(Arrays.toString(result));
            return;
        }

        if(listA[0] >= listB[0]) {
            firstList = listB;
            secondList = listA;
        }else{
            firstList = listA;
            secondList = listB;
        }

        int firstListIndexTracker = 0;
        int secondListIndexTracker = 0;

        int i = 0;
        while(i < firstList.length + secondList.length){
            //we have reached the end of second list
            if(secondListIndexTracker > secondList.length - 1){
                result[i] = firstList[firstListIndexTracker];
                firstListIndexTracker++;
                i++;
                continue;
            }

            if(firstListIndexTracker > firstList.length - 1){
                result[i] = secondList[secondListIndexTracker];
                secondListIndexTracker++;
                i++;
                continue;
            }


            if(firstList[firstListIndexTracker] < secondList[secondListIndexTracker]){
                result[i] = firstList[firstListIndexTracker];
                firstListIndexTracker++;
            } else if (firstList[firstListIndexTracker] > secondList[secondListIndexTracker]) {
                result[i] = secondList[secondListIndexTracker];
                secondListIndexTracker++;
            } else if (firstList[firstListIndexTracker] == secondList[secondListIndexTracker]){
                result[i] = firstList[firstListIndexTracker];
                i++;
                result[i] = secondList[secondListIndexTracker];
                firstListIndexTracker++;
                secondListIndexTracker++;

            }
            i++;

        }

        System.out.println(Arrays.toString(result));


    }

}
