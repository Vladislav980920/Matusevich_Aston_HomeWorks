package by.matusevich.find.human.HomeWork_1;

import by.matusevich.find.human.HomeWork_1.api.SimpelHashMap;

public class HashMapDemo {
    public static void main(String[] args) {
        SimpelHashMap<String, Integer> map = new SimpelHashMap<>();

        System.out.println("=== Добавление элементов ===");
        map.put("Apple", 10);
        map.put("Banana", 20);
        map.put("Orange", 30);
        map.put("Apple", 15);
        System.out.println("Размером: " + map.size());

        System.out.println("\n=== Получение значений ===");
        System.out.println("Apple " + map.get("Apple"));
        System.out.println("Banana " + map.get("Banana"));
        System.out.println("Orange " + map.get("Orange"));

        System.out.println("\n=== Удаление элементов ===");
        Integer removed = map.remove("Apple");
        System.out.println("Удаление: " + removed);
        System.out.println("Banana после удаления: " + map.get("Banana"));
        System.out.println("Размер: " + map.size());

        System.out.println("\n=== Работа с null ===");
        map.put(null, 100);
        System.out.println("null ключ: " + map.get(null));
        System.out.println("Содержит null? " + map.containsKey(null));

    }
}
