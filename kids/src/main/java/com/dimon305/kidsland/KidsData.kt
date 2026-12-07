package com.dimon305.kidsland

data class KidAnimal(
    val key: String,
    val ruName: String,
    val voice: String? = null
)

object KidsData {

    val animals: List<KidAnimal> = listOf(
        KidAnimal("bear", "Мишка"),
        KidAnimal("buffalo", "Буйволик"),
        KidAnimal("chick", "Цыпа", voice = "peeps"),
        KidAnimal("chicken", "Курочка"),
        KidAnimal("cow", "Коровка", voice = "moo"),
        KidAnimal("crocodile", "Крокодил"),
        KidAnimal("dog", "Пёсик", voice = "bark"),
        KidAnimal("duck", "Уточка"),
        KidAnimal("elephant", "Слонёнок"),
        KidAnimal("frog", "Лягушонок", voice = "frog"),
        KidAnimal("giraffe", "Жирафик"),
        KidAnimal("goat", "Козлик", voice = "bleat"),
        KidAnimal("gorilla", "Горилла"),
        KidAnimal("hippo", "Бегемотик"),
        KidAnimal("horse", "Лошадка", voice = "whinny"),
        KidAnimal("monkey", "Обезьянка"),
        KidAnimal("moose", "Лосик"),
        KidAnimal("narwhal", "Нарвал"),
        KidAnimal("owl", "Совёнок"),
        KidAnimal("panda", "Панда"),
        KidAnimal("parrot", "Попугайчик"),
        KidAnimal("penguin", "Пингвинчик"),
        KidAnimal("pig", "Поросёнок", voice = "squeal"),
        KidAnimal("rabbit", "Зайчик"),
        KidAnimal("rhino", "Носорог"),
        KidAnimal("sloth", "Ленивчик"),
        KidAnimal("snake", "Змейка"),
        KidAnimal("walrus", "Моржик"),
        KidAnimal("whale", "Китик"),
        KidAnimal("zebra", "Зебра")
    )

    fun byKey(key: String): KidAnimal = animals.first { it.key == key }

    fun drawableRes(key: String): String = "img_$key"

    val soundingAnimals: List<KidAnimal> get() = animals.filter { it.voice != null }

    val colorNames = listOf(
        "Красный" to "balloon_red",
        "Синий" to "balloon_blue",
        "Зелёный" to "balloon_green",
        "Жёлтый" to "balloon_yellow",
        "Оранжевый" to "balloon_orange",
        "Фиолетовый" to "balloon_purple"
    )

    val noteNames = listOf("До", "Ре", "Ми", "Фа", "Соль", "Ля", "Си", "До↑")

    val songs: List<Pair<String, List<Int>>> = listOf(
        "В лесу родилась ёлочка" to listOf(4, 4, 3, 2, 2, 3, 2, 1, 0, 0, 1, 2, 3, 3, 3),
        "Кузнечик" to listOf(4, 4, 4, 4, 4, 4, 4, 2, 0, 0, 0, 0),
        "Как под горкой" to listOf(3, 3, 2, 1, 2, 2, 1, 0, 1, 1, 0, 0)
    )
}
