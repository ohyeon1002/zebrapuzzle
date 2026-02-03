package zebrapuzzle;

import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

enum Color {
    Red, Green, White, Yellow, Blue
}

enum Person {
    England, Sweden, Denmark, Norway, Germany
}

enum Drink {
    Tea, Coffee, Milk, Beer, Water
}

enum Tobacco {
    Pallmall, Dunhill, Blend, Bluemaster, Prince
}

enum Pet {
    Dog, Bird, Cat, Horse, Fish
}

class House {
    public Color color;
    public Person person;
    public Drink drink;
    public Tobacco tobacco;
    public Pet pet;

    public House color(Color color) {
        this.color = color;
        return this;
    }

    public House person(Person person) {
        this.person = person;
        return this;
    }

    public House drink(Drink drink) {
        this.drink = drink;
        return this;
    }

    public House tobacco(Tobacco tobacco) {
        this.tobacco = tobacco;
        return this;
    }

    public House pet(Pet pet) {
        this.pet = pet;
        return this;
    }

    public String toString() {
        return this.person + " person lives in a " + this.color + " house, drinks " + this.drink + ", smokes "
                + this.tobacco + ", and pets " + this.pet + ".";
    }
}

interface Rule {
    boolean check(List<House> houses);
}

class Merger {
    private static final Field[] HOUSE_FIELDS = House.class.getDeclaredFields();

    static {
        for (Field field : HOUSE_FIELDS)
            field.setAccessible(true);
    };

    private boolean isSuceed = false;

    private List<Rule> locRules = new ArrayList<>();

    private int findIndexByColor(List<House> houses, Color value) {
        for (int i = 0; i < houses.size(); i++) {
            if (value == houses.get(i).color)
                return i;
        }
        return -1;
    }

    private int findIndexByPerson(List<House> houses, Person value) {
        for (int i = 0; i < houses.size(); i++) {
            if (value == houses.get(i).person)
                return i;
        }
        return -1;
    }

    private int findIndexByDrink(List<House> houses, Drink value) {
        for (int i = 0; i < houses.size(); i++) {
            if (value == houses.get(i).drink)
                return i;
        }
        return -1;
    }

    private int findIndexByTobacco(List<House> houses, Tobacco value) {
        for (int i = 0; i < houses.size(); i++) {
            if (value == houses.get(i).tobacco)
                return i;
        }
        return -1;
    }

    private int findIndexByPet(List<House> houses, Pet value) {
        for (int i = 0; i < houses.size(); i++) {
            if (value == houses.get(i).pet)
                return i;
        }
        return -1;
    }

    public boolean doHousesContradict(House one, House another) {
        for (Field field : HOUSE_FIELDS) {
            try {
                Object oneField = field.get(one);
                Object anotherField = field.get(another);
                if (oneField != null && anotherField != null && !oneField.equals(anotherField))
                    return true;
            } catch (IllegalAccessException e) {
                System.err.println(e.getMessage());
            }
        }
        return false;
    }

    public House mergeHouses(House one, House another) {
        if (doHousesContradict(one, another))
            return null;
        House newHouse = new House();
        newHouse.color = (one.color != null) ? one.color : another.color;
        newHouse.person = (one.person != null) ? one.person : another.person;
        newHouse.drink = (one.drink != null) ? one.drink : another.drink;
        newHouse.tobacco = (one.tobacco != null) ? one.tobacco : another.tobacco;
        newHouse.pet = (one.pet != null) ? one.pet : another.pet;
        return newHouse;
    }

    public void mergeRecur(int fragIdx, List<House> fragments, List<House> bundles) {
        // 1단계 종료조건 - 5개 다 완성
        if (isSuceed)
            return;
        if (fragIdx == fragments.size()) {
            permuteRecur(0, bundles, new ArrayList<>(), new boolean[5]);
            return;
        }

        // 1단계 - 모순 없이 가능한 조합을 탐색
        House houseToPut = fragments.get(fragIdx);
        for (int i = 0; i < 5; i++) {
            House mergedHouse = mergeHouses(bundles.get(i), houseToPut);
            if (mergedHouse != null) {
                List<House> lastCopy = new ArrayList<>(bundles);
                lastCopy.set(i, mergedHouse);
                mergeRecur(fragIdx + 1, fragments, lastCopy);
            } else
                continue;
        }
    }

    public void permuteRecur(int depth, List<House> bundles, List<House> town, boolean[] visited) {
        // 2단계 종료조건 - 5개 다 배치
        if (isSuceed)
            return;
        if (depth == 5) {
            if (checkLocRules(town)) {
                printAnswer(town);
                isSuceed = true;
            }
            return;
        }

        // 2단계 - 조합을 규칙에 맞게 배치
        for (int i = 0; i < 5; i++) {
            if (!visited[i]) {
                List<House> townCopy = new ArrayList<>(town);
                townCopy.add(bundles.get(i));
                visited[i] = true;
                permuteRecur(depth + 1, bundles, townCopy, visited);
                visited[i] = false;
            }
        }
    }

    public boolean checkLocRules(List<House> townCandidate) {
        return locRules.stream().allMatch(r -> r.check(townCandidate));
    }

    public void printAnswer(List<House> town) {
        String format = "| %-12s ";

        town.forEach(h -> System.out.printf(format, h.color));
        System.out.println("|");

        town.forEach(h -> System.out.printf(format, h.person));
        System.out.println("|");

        town.forEach(h -> System.out.printf(format, h.drink));
        System.out.println("|");

        town.forEach(h -> System.out.printf(format, h.tobacco));
        System.out.println("|");

        town.forEach(h -> System.out.printf(format, h.pet));
        System.out.println("|");

        int fishIdx = findIndexByPet(town, Pet.Fish);
        System.out.println("\nThe answer is: " + town.get(fishIdx).person);
    }

    public Merger() {
        // 초록 집은 하얀 집의 바로 왼쪽에 있다.
        locRules.add(houses -> {
            int greenIdx = findIndexByColor(houses, Color.Green);
            int whiteIdx = findIndexByColor(houses, Color.White);
            if (greenIdx != -1 && whiteIdx != -1)
                return greenIdx + 1 == whiteIdx;
            return false;
        });

        // 한 가운데 사는 사람은 우유를 마신다.
        locRules.add(houses -> {
            Drink middleDrink = houses.get(2).drink;
            if (middleDrink != null)
                return middleDrink.equals(Drink.Milk);
            return false;
        });

        // 노르웨이인은 첫 번째 집에 산다.
        locRules.add(houses -> {
            int norIdx = findIndexByPerson(houses, Person.Norway);
            if (norIdx != -1)
                return norIdx == 0;
            return false;
        });

        // 블렌드(Blend) 담배를 피우는 사람은 고양이를 기르는 사람의 옆집에 산다.
        locRules.add(houses -> {
            int blendIdx = findIndexByTobacco(houses, Tobacco.Blend);
            int catIdx = findIndexByPet(houses, Pet.Cat);
            if (blendIdx != -1 && catIdx != -1)
                return Math.abs(blendIdx - catIdx) == 1;
            return false;
        });

        // 말을 기르는 사람은 던힐 담배를 피우는 사람의 옆집에 산다.
        locRules.add(houses -> {
            int horseIdx = findIndexByPet(houses, Pet.Horse);
            int dunIdx = findIndexByTobacco(houses, Tobacco.Dunhill);
            if (horseIdx != -1 && dunIdx != -1)
                return Math.abs(horseIdx - dunIdx) == 1;
            return false;
        });

        // 노르웨이인은 파란 집 옆에 산다.
        locRules.add(houses -> {
            int norIdx = findIndexByPerson(houses, Person.Norway);
            int blueIdx = findIndexByColor(houses, Color.Blue);
            if (norIdx != -1 && blueIdx != -1)
                return Math.abs(norIdx - blueIdx) == 1;
            return false;
        });

        // 블렌드 담배를 피우는 사람은 생수를 마시는 사람과 이웃이다.
        locRules.add(houses -> {
            int blendIdx = findIndexByTobacco(houses, Tobacco.Blend);
            int waterIdx = findIndexByDrink(houses, Drink.Water);
            if (blendIdx != -1 && waterIdx != -1)
                return Math.abs(blendIdx - waterIdx) == 1;
            return false;
        });
    }

}

public class SolveHouseQuiz {

    public static List<House> setEnv() {
        List<House> fragments = new ArrayList<>();

        // 영국인은 빨간 집에 산다.
        House engRedHouse = new House().color(Color.Red).person(Person.England);
        fragments.add(engRedHouse);
        // 스웨덴인은 개를 기른다.
        House sweDogHouse = new House().person(Person.Sweden).pet(Pet.Dog);
        fragments.add(sweDogHouse);
        // 덴마크인은 차를 마신다.
        House dnkTeaHouse = new House().person(Person.Denmark).drink(Drink.Tea);
        fragments.add(dnkTeaHouse);
        // 초록 집에 사는 사람은 커피를 마신다.
        House greenCofffeeHouse = new House().color(Color.Green).drink(Drink.Coffee);
        fragments.add(greenCofffeeHouse);
        // 팰맬(Pall mall) 담배를 피우는 사람은 새를 기른다.
        House palBirdHouse = new House().pet(Pet.Bird).tobacco(Tobacco.Pallmall);
        fragments.add(palBirdHouse);
        // 노란 집 사람은 던힐(Dunhill) 담배를 피운다.
        House yellowDunHouse = new House().color(Color.Yellow).tobacco(Tobacco.Dunhill);
        fragments.add(yellowDunHouse);
        // 블루매스터(Blue master) 담배를 피우는 사람은 맥주를 마신다.
        House bluemaBeerHosue = new House().tobacco(Tobacco.Bluemaster).drink(Drink.Beer);
        fragments.add(bluemaBeerHosue);
        // 독일인은 프린스(Prince) 담배를 피운다.
        House gerPrinceHouse = new House().person(Person.Germany).tobacco(Tobacco.Prince);
        fragments.add(gerPrinceHouse);
        // 초록 집은 하얀 집의 바로 왼쪽에 있다.
        House whiteHouse = new House().color(Color.White);
        fragments.add(whiteHouse);
        // 한 가운데 사는 사람은 우유를 마신다.
        House milkHouse = new House().drink(Drink.Milk);
        fragments.add(milkHouse);
        // 노르웨이인은 첫 번째 집에 산다.
        House norHouse = new House().person(Person.Norway);
        fragments.add(norHouse);
        // 블렌드(Blend) 담배를 피우는 사람은 고양이를 기르는 사람의 옆집에 산다.
        House blendHouse = new House().tobacco(Tobacco.Blend);
        fragments.add(blendHouse);
        House catHouse = new House().pet(Pet.Cat);
        fragments.add(catHouse);
        // 말을 기르는 사람은 던힐 담배를 피우는 사람의 옆집에 산다.
        House horseHouse = new House().pet(Pet.Horse);
        fragments.add(horseHouse);
        // 노르웨이인은 파란 집 옆에 산다.
        House blueHouse = new House().color(Color.Blue);
        fragments.add(blueHouse);
        // 블렌드 담배를 피우는 사람은 생수를 마시는 사람과 이웃이다.
        House waterHouse = new House().drink(Drink.Water);
        fragments.add(waterHouse);
        // 그렇다면, 물고기를 기르는 사람은 어느 나라 사람일까?
        House fishHouse = new House().pet(Pet.Fish);
        fragments.add(fishHouse);

        return fragments;
    }

    public static void main(String[] args) {
        List<House> fragments = setEnv();

        Merger merger = new Merger();

        List<House> bundles = new ArrayList<>(5);
        for (int i = 0; i < 5; i++) {
            bundles.add(new House());
        }

        merger.mergeRecur(0, fragments, bundles);
    }
}
