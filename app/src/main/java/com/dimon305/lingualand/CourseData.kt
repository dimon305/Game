package com.dimon305.lingualand

data class Question(
    val text: String,
    val options: List<String>,
    val correct: Int
)

data class Lesson(
    val title: String,
    val questions: List<Question>
)

data class Course(
    val emoji: String,
    val title: String,
    val description: String,
    val lessons: List<Lesson>
)

object CourseData {

    private fun q(text: String, vararg options: String) = Question(text, options.toList(), 0)

    val courses: List<Course> = listOf(

        Course("🟢", "Основы", "Первые слова и приветствия", listOf(
            Lesson("Приветствия", listOf(
                q("Как сказать «привет»?", "Hello", "Goodbye", "Thanks", "Please"),
                q("Переведи: Good morning", "Доброе утро", "Добрый вечер", "Спокойной ночи", "До свидания"),
                q("Как сказать «пока»?", "Bye", "Hi", "Yes", "No"),
                q("Как сказать «Как дела?»", "How are you?", "Who are you?", "Where are you?", "How old are you?"),
                q("Переведи: See you later", "Увидимся позже", "Увидимся завтра", "До встречи утром", "Скоро позвоню")
            )),
            Lesson("Простые слова", listOf(
                q("Как сказать «да»?", "Yes", "No", "OK", "Not"),
                q("Переведи: water", "вода", "огонь", "ветер", "земля"),
                q("Как сказать «дом»?", "House", "Horse", "Hat", "Hand"),
                q("Переведи: book", "книга", "тетрадь", "ручка", "сумка"),
                q("Как сказать «спасибо»?", "Thank you", "Please", "Sorry", "Hello")
            )),
            Lesson("Знакомство", listOf(
                q("Как сказать «Меня зовут Анна»?", "My name is Anna", "I am from Anna", "My is Anna name", "Me name Anna"),
                q("Переведи: Nice to meet you", "Приятно познакомиться", "Скоро увидимся", "Как поживаешь", "Всего хорошего"),
                q("Как спросить «Откуда ты?»", "Where are you from?", "What are you from?", "Who are you?", "When are you from?"),
                q("Переведи: I am 20 years old", "Мне 20 лет", "Я живу 20 лет", "У меня 20 лет", "Я в 20 лет"),
                q("Как ответить на «Nice to meet you»?", "Nice to meet you too", "And me too nice", "Me too meet", "Nice too you")
            )),
            Lesson("Вежливые слова", listOf(
                q("Как сказать «пожалуйста»?", "Please", "Thanks", "Sorry", "Hello"),
                q("Переведи: Excuse me", "Извините (обратить внимание)", "Простите (сожалею)", "Не за что", "Добро пожаловать"),
                q("Как сказать «извини» (сожалею)?", "Sorry", "Please", "Welcome", "Maybe"),
                q("Как сказать «Не за что» (в ответ на спасибо)?", "You're welcome", "You are welcome back", "No thanks", "Not at you"),
                q("Переведи: Have a nice day", "Хорошего дня", "Доброе утро", "Увидимся", "Спокойной ночи")
            ))
        )),

        Course("🍎", "Еда и напитки", "Продукты, кафе и рестораны", listOf(
            Lesson("Фрукты и овощи", listOf(
                q("Как сказать «яблоко»?", "Apple", "Orange", "Lemon", "Potato"),
                q("Переведи: bread", "хлеб", "масло", "сыр", "молоко"),
                q("Как сказать «морковь»?", "Carrot", "Cabbage", "Tomato", "Cherry"),
                q("Переведи: banana", "банан", "баклажан", "буфет", "бульон"),
                q("Как сказать «картофель»?", "Potato", "Tomato", "Carrot", "Apple")
            )),
            Lesson("Напитки", listOf(
                q("Как сказать «вода»?", "Water", "Wine", "Milk", "Juice"),
                q("Переведи: tea", "чай", "кофе", "сок", "суп"),
                q("Как сказать «кофе»?", "Coffee", "Tea", "Milk", "Cocoa"),
                q("Переведи: milk", "молоко", "мёд", "масло", "мел"),
                q("Как сказать «апельсиновый сок»?", "Orange juice", "Apple water", "Juice orange", "Lemon tea")
            )),
            Lesson("В ресторане", listOf(
                q("Как попросить меню?", "The menu, please", "Menu for me", "I want menu", "Give menu now"),
                q("Переведи: I would like a coffee", "Я бы хотел кофе", "Я люблю кофе", "Мне не нужен кофе", "Я пью кофе"),
                q("Как попросить счёт?", "The bill, please", "The food, please", "Money here", "Pay me now"),
                q("Переведи: delicious", "вкусный", "дорогой", "полезный", "горячий"),
                q("Как спросить «Сколько это стоит?»", "How much is it?", "How many is it?", "What cost here?", "How money it?")
            )),
            Lesson("Приём пищи", listOf(
                q("Как сказать «завтрак»?", "Breakfast", "Lunch", "Dinner", "Supper"),
                q("Переведи: dinner", "ужин", "обед", "завтрак", "перекус"),
                q("Как сказать «Я голоден»?", "I am hungry", "I am angry", "I am thirsty", "I am happy"),
                q("Переведи: I am thirsty", "Я хочу пить", "Я хочу есть", "Я устал", "Я сплю"),
                q("Как сказать «обед»?", "Lunch", "Dinner", "Breakfast", "Water")
            ))
        )),

        Course("🐱", "Животные", "От котика до льва", listOf(
            Lesson("Домашние животные", listOf(
                q("Как сказать «кот»?", "Cat", "Dog", "Cow", "Rat"),
                q("Переведи: dog", "собака", "кошка", "коза", "гусь"),
                q("Как сказать «лошадь»?", "Horse", "House", "Mouse", "Goose"),
                q("Переведи: cow", "корова", "кролик", "курица", "коза"),
                q("Как сказать «курица»?", "Chicken", "Kitchen", "Kitten", "Cheese")
            )),
            Lesson("Дикие животные", listOf(
                q("Как сказать «лев»?", "Lion", "Bear", "Wolf", "Fox"),
                q("Переведи: bear", "медведь", "пчела", "пингвин", "панда"),
                q("Как сказать «волк»?", "Wolf", "Lion", "Tiger", "Fish"),
                q("Переведи: tiger", "тигр", "лиса", "заяц", "волк"),
                q("Как сказать «обезьяна»?", "Monkey", "Donkey", "Turkey", "Money")
            )),
            Lesson("Птицы и море", listOf(
                q("Как сказать «птица»?", "Bird", "Fish", "Bear", "Bat"),
                q("Переведи: fish", "рыба", "птица", "кит", "краб"),
                q("Кто из них морской обитатель с восемью лапами?", "Octopus", "Ostrich", "Dolphin", "Otter"),
                q("Переведи: dolphin", "дельфин", "тюлень", "краб", "кит"),
                q("Как сказать «орёл»?", "Eagle", "Owl", "Eel", "Ant")
            )),
            Lesson("Маленькие существа", listOf(
                q("Как сказать «пчела»?", "Bee", "Fly", "Bug", "Ant"),
                q("Переведи: mouse", "мышь", "крыса", "крот", "моль"),
                q("Как сказать «муравей»?", "Ant", "Bee", "Fly", "Flea"),
                q("Переведи: butterfly", "бабочка", "муравей", "стрекоза", "паук"),
                q("Как сказать «паук»?", "Spider", "Lizard", "Squirrel", "Sparrow")
            ))
        )),

        Course("🎨", "Цвета и числа", "Цвета, счёт и порядок", listOf(
            Lesson("Цвета", listOf(
                q("Как сказать «красный»?", "Red", "Blue", "Green", "Black"),
                q("Переведи: blue", "синий", "белый", "жёлтый", "серый"),
                q("Как сказать «зелёный»?", "Green", "Grey", "Gold", "Glow"),
                q("Переведи: white", "белый", "чёрный", "синий", "рыжий"),
                q("Как сказать «жёлтый»?", "Yellow", "Yell", "Green", "Brown")
            )),
            Lesson("Числа 1–10", listOf(
                q("Как сказать «семь»?", "Seven", "Eleven", "Six", "Nine"),
                q("Переведи: three", "три", "тринадцать", "тридцать", "дерево"),
                q("Как сказать «девять»?", "Nine", "Five", "Ten", "Four"),
                q("Переведи: eight", "восемь", "семь", "пять", "шесть"),
                q("Число two — это:", "2", "10", "12", "20")
            )),
            Lesson("Числа 11–100", listOf(
                q("Как сказать «двадцать»?", "Twenty", "Twelve", "Two", "Two hundred"),
                q("Переведи: fifteen", "пятнадцать", "пять", "пятьдесят", "пятьсот"),
                q("Как сказать «сорок»?", "Forty", "Fourteen", "Four", "Fifty"),
                q("Переведи: one hundred", "сто", "тысяча", "миллион", "десять"),
                q("Как сказать «тринадцать»?", "Thirteen", "Thirty", "Three", "Thirsty")
            )),
            Lesson("Порядковые числа", listOf(
                q("Как сказать «первый»?", "First", "One", "Once", "Forward"),
                q("Переведи: second", "второй", "секунда", "следующий", "средний"),
                q("Как сказать «третий»?", "Third", "Thrice", "Thirdteen", "Thirteenth"),
                q("Переведи: last", "последний", "поздний", "длинный", "лёгкий"),
                q("Как сказать «пятый»?", "Fifth", "Fifty", "Five", "Fifteen")
            ))
        )),

        Course("👨‍👩‍👧", "Семья", "Расскажи о своих близких", listOf(
            Lesson("Члены семьи", listOf(
                q("Как сказать «мать»?", "Mother", "Father", "Brother", "Sister"),
                q("Переведи: father", "отец", "мать", "брат", "дедушка"),
                q("Как сказать «сестра»?", "Sister", "Brother", "Miss", "Mister"),
                q("Переведи: son", "сын", "солнце", "дочь", "племянник"),
                q("Как сказать «бабушка»?", "Grandmother", "Grandfather", "Girlfriend", "Godmother")
            )),
            Lesson("Возраст", listOf(
                q("Как спросить «Сколько тебе лет?»", "How old are you?", "How are you old?", "What age you?", "How many years you?"),
                q("Переведи: My sister is 10", "Моей сестре 10 лет", "Моя сестра 10 раз", "Сестра и 10", "Моя сестра на 10"),
                q("Как сказать «Мне 25 лет»?", "I am 25 years old", "I have 25 years", "Me 25 old", "My age 25 years"),
                q("Переведи: birthday", "день рождения", "день недели", "выходной", "будни"),
                q("Как сказать «Ему 30»?", "He is 30", "He are 30", "His 30 years", "Him 30 old")
            )),
            Lesson("Внешность", listOf(
                q("Как сказать «высокий»?", "Tall", "Small", "Short", "Long"),
                q("Переведи: beautiful", "красивый", "быстрый", "умный", "смелый"),
                q("Как сказать «короткие волосы»?", "Short hair", "Small hair", "Cut hair", "Low hair"),
                q("Переведи: eyes", "глаза", "уши", "нос", "губы"),
                q("Как сказать «У него борода»?", "He has a beard", "He is a beard", "He beard has", "Him beard")
            )),
            Lesson("Характер", listOf(
                q("Как сказать «дружелюбный»?", "Friendly", "Friend", "Friendship", "Freely"),
                q("Переведи: smart", "умный", "милый", "грустный", "слабый"),
                q("Как сказать «смешной»?", "Funny", "Sunny", "Fun", "Honey"),
                q("Переведи: lazy", "ленивый", "любопытный", "ловкий", "ласковый"),
                q("Как сказать «Она добрая»?", "She is kind", "She has kind", "She kind is", "Her kind")
            ))
        )),

        Course("🏠", "Дом", "Комнаты, мебель и вещи", listOf(
            Lesson("Комнаты", listOf(
                q("Как сказать «кухня»?", "Kitchen", "Chicken", "Room", "Hall"),
                q("Переведи: bedroom", "спальня", "ванная", "кухня", "балкон"),
                q("Как сказать «ванная»?", "Bathroom", "Bedroom", "Living room", "Basement"),
                q("Переведи: living room", "гостиная", "столовая", "прихожая", "кладовая"),
                q("Как сказать «дверь»?", "Door", "Floor", "Wall", "Roof")
            )),
            Lesson("Мебель", listOf(
                q("Как сказать «стол»?", "Table", "Chair", "Wall", "Lamp"),
                q("Переведи: chair", "стул", "стол", "диван", "шкаф"),
                q("Как сказать «кровать»?", "Bed", "Bad", "Bench", "Sofa"),
                q("Переведи: wardrobe", "шкаф", "комод", "полка", "ковёр"),
                q("Как сказать «диван»?", "Sofa", "Shelf", "Seat", "Stand")
            )),
            Lesson("Посуда", listOf(
                q("Как сказать «тарелка»?", "Plate", "Place", "Glass", "Pan"),
                q("Переведи: spoon", "ложка", "вилка", "нож", "чашка"),
                q("Как сказать «вилка»?", "Fork", "Work", "Knife", "Pork"),
                q("Переведи: cup", "чашка", "кастрюля", "тарелка", "графин"),
                q("Как сказать «холодильник»?", "Fridge", "Freeze", "Furnace", "Freezer")
            )),
            Lesson("В доме", listOf(
                q("Как сказать «окно»?", "Window", "Wind", "Wall", "Door"),
                q("Переведи: floor", "пол", "потолок", "стена", "крыша"),
                q("Как сказать «ключ»?", "Key", "Lock", "Chain", "Bell"),
                q("Переведи: light", "свет", "тень", "ночь", "лужа"),
                q("Как сказать «сад»?", "Garden", "Garage", "Gate", "Glass")
            ))
        )),

        Course("✈️", "Путешествия", "Аэропорт, отель, дорога", listOf(
            Lesson("В аэропорту", listOf(
                q("Как сказать «билет»?", "Ticket", "Jacket", "Packet", "Baggage"),
                q("Переведи: passport", "паспорт", "виза", "багаж", "посадка"),
                q("Как сказать «багаж»?", "Luggage", "Passage", "Package", "Portage"),
                q("Переведи: flight", "рейс", "поезд", "дорога", "погода"),
                q("Как сказать «регистрация на рейс»?", "Check-in", "Check-out", "Check-up", "Check-on")
            )),
            Lesson("В отеле", listOf(
                q("Как сказать «номер в отеле»?", "Room", "Rest", "Rent", "Hotel"),
                q("Переведи: reservation", "бронь", "приёмная", "регистратура", "счёт"),
                q("Как сказать «ключ от номера»?", "Room key", "Room door", "Hotel key room", "Key of number"),
                q("Переведи: I have a reservation", "У меня забронирован номер", "У меня есть комната", "Я здесь живу", "Я хочу номер"),
                q("Как сказать «Чем могу помочь?»", "How can I help you?", "What I help you?", "How I can you help?", "Where help you?")
            )),
            Lesson("Транспорт", listOf(
                q("Как сказать «поезд»?", "Train", "Tram", "Truck", "Plane"),
                q("Переведи: bus stop", "автобусная остановка", "автобус", "маршрут", "вокзал"),
                q("Как сказать «самолёт»?", "Plane", "Plant", "Plate", "Boat"),
                q("Как сказать «метро»?", "Underground", "Underwood", "Underline", "Overground"),
                q("Как попросить «Остановите здесь, пожалуйста»?", "Stop here, please", "End here, please", "Stand there, please", "Finish here")
            )),
            Lesson("Направления", listOf(
                q("Как сказать «направо»?", "Turn right", "Turn left", "Go back", "Go straight"),
                q("Переведи: straight ahead", "прямо впереди", "назад", "налево", "вокруг"),
                q("Как спросить «Где вокзал?»", "Where is the station?", "What is the station?", "When is the station?", "Who station is?"),
                q("Переведи: near", "рядом", "далеко", "впереди", "внутри"),
                q("Как спросить «Далеко ли это?»", "Is it far?", "Is it near?", "How far you?", "Where far it?")
            ))
        )),

        Course("💼", "Работа", "Офис, профессии, собеседование", listOf(
            Lesson("Профессии", listOf(
                q("Как сказать «врач»?", "Doctor", "Dentist", "Driver", "Director"),
                q("Переведи: teacher", "учитель", "студент", "врач", "водитель"),
                q("Как сказать «инженер»?", "Engineer", "Emergency", "Insurer", "Entrant"),
                q("Переведи: programmer", "программист", "продюсер", "прораб", "почтальон"),
                q("Как сказать «пожарный»?", "Firefighter", "Fisherman", "Firewood", "Farmer")
            )),
            Lesson("В офисе", listOf(
                q("Как сказать «совещание»?", "Meeting", "Greeting", "Training", "Marketing"),
                q("Переведи: deadline", "крайний срок", "обеденный перерыв", "отпуск", "должность"),
                q("Как сказать «отчёт»?", "Report", "Resort", "Repeat", "Record"),
                q("Переведи: colleague", "коллега", "начальник", "клиент", "кандидат"),
                q("Как сказать «зарплата»?", "Salary", "Gallery", "Sales", "Warranty")
            )),
            Lesson("Рабочий день", listOf(
                q("Как сказать «Я работаю в офисе»?", "I work in an office", "I working office", "I am work in office", "Me works office"),
                q("Переведи: I start work at 9", "Я начинаю работу в 9", "Я заканчиваю в 9", "Я работаю 9 часов", "Мне 9 лет работы"),
                q("Как сказать «перерыв»?", "Break", "Brake", "Rest-day", "Pause-hour"),
                q("Переведи: I am busy", "Я занят", "Я свободен", "Я устал", "Я болен"),
                q("Как сказать «отпуск»?", "Vacation", "Vocation", "Vacancy", "Location")
            )),
            Lesson("Собеседование", listOf(
                q("Как сказать «резюме»?", "Resume", "Review", "Reserve", "Removal"),
                q("Переведи: experience", "опыт", "экспертиза", "экзамен", "экспорт"),
                q("Как сказать «Расскажите о себе»?", "Tell me about yourself", "Say me you", "Talk myself", "Tell about me"),
                q("Переведи: full-time", "полный рабочий день", "частичная занятость", "сверхурочные", "удалённо"),
                q("Как спросить «Когда я могу начать?»", "When can I start?", "When I can start?", "When start me?", "What can I start?")
            ))
        )),

        Course("⏰", "Время и дни", "Дни, часы, месяцы", listOf(
            Lesson("Дни недели", listOf(
                q("Как сказать «понедельник»?", "Monday", "Munday", "Sunday", "Month"),
                q("Переведи: Friday", "пятница", "вторник", "среда", "суббота"),
                q("Как сказать «среда»?", "Wednesday", "Thursday", "Tuesday", "Wensday"),
                q("Переведи: weekend", "выходные", "будни", "неделя", "вечер"),
                q("Как сказать «воскресенье»?", "Sunday", "Saturday", "Sun day", "Monday")
            )),
            Lesson("Время суток", listOf(
                q("Как сказать «утро»?", "Morning", "Evening", "Night", "Noon"),
                q("Переведи: afternoon", "день после полудня", "ночь", "рассвет", "закат"),
                q("Как сказать «ночь»?", "Night", "Light", "Knight", "Midnight"),
                q("Переведи: Good night", "Спокойной ночи", "Добрый вечер", "Хорошего дня", "Увидимся ночью"),
                q("Как сказать «Сейчас полдень»?", "It is noon", "It is night", "It is nine", "It is moon")
            )),
            Lesson("Часы", listOf(
                q("Как спросить «Который час?»", "What time is it?", "What is it time?", "How time is now?", "When is time?"),
                q("Переведи: It is 3 o'clock", "Сейчас 3 часа", "Это 3 минуты", "Время 3 дня", "Мы в 3"),
                q("Как сказать «полчаса»?", "Half an hour", "Hour and half", "Half hour ago", "An hour half"),
                q("Переведи: minute", "минута", "момент", "миг", "месяц"),
                q("Как сказать «опоздать»?", "Be late", "Be last", "Be long", "Be least")
            )),
            Lesson("Месяцы и сезоны", listOf(
                q("Как сказать «январь»?", "January", "Juniper", "February", "Geranium"),
                q("Переведи: summer", "лето", "зима", "осень", "жара"),
                q("Как сказать «зима»?", "Winter", "Water", "Wind", "Winner"),
                q("Переведи: September", "сентябрь", "декабрь", "седьмой", "семестр"),
                q("Как сказать «весна»?", "Spring", "String", "Sprint", "Sprink")
            ))
        )),

        Course("📝", "Грамматика", "Present Simple без боли", listOf(
            Lesson("am / is / are", listOf(
                q("Как сказать «Я учитель»?", "I am a teacher", "I is a teacher", "I are a teacher", "I be teacher"),
                q("Выбери: She ___ a doctor", "is", "am", "are", "be"),
                q("Выбери: They ___ friends", "are", "is", "am", "be"),
                q("Как сказать «Он дома»?", "He is at home", "He am at home", "He are home", "He be at home"),
                q("Выбери: We ___ happy", "are", "is", "am", "been")
            )),
            Lesson("Present Simple", listOf(
                q("Выбери: I ___ coffee every morning", "drink", "drinks", "drinking", "drank"),
                q("Выбери: She ___ to school", "goes", "go", "going", "gone"),
                q("Как сказать «Он живёт в Москве»?", "He lives in Moscow", "He live in Moscow", "He is live in Moscow", "He living Moscow"),
                q("Выбери: We ___ TV in the evening", "watch", "watches", "watching", "watched"),
                q("Как сказать «Кошка спит»?", "The cat sleeps", "The cat sleep", "The cat sleeping", "Cat is sleep")
            )),
            Lesson("Вопросы и отрицания", listOf(
                q("Выбери: ___ you like pizza?", "Do", "Does", "Are", "Is"),
                q("Выбери: She ___ not work here", "does", "do", "is", "has"),
                q("Как спросить «Ты говоришь по-английски?»", "Do you speak English?", "Does you speak English?", "Are you speak English?", "Is you speak English?"),
                q("Выбери: I ___ like fish", "don't", "doesn't", "am not", "isn't"),
                q("Как сказать «Он не курит»?", "He doesn't smoke", "He don't smoke", "He not smoke", "He isn't smoke")
            )),
            Lesson("Наречия частоты", listOf(
                q("Выбери: I ___ get up at 7 (всегда)", "always", "never", "seldom", "rarely"),
                q("Переведи: usually", "обычно", "редко", "никогда", "скоро"),
                q("Выбери: She ___ late (никогда)", "is never", "never is", "never be", "is not never"),
                q("Переведи: sometimes", "иногда", "часто", "всегда", "скоро"),
                q("Как сказать «часто»?", "Often", "Never", "Ever", "Soon")
            ))
        )),

        Course("🌤", "Погода", "Солнце, дождь и одежда", listOf(
            Lesson("Погода", listOf(
                q("Как сказать «дождь»?", "Rain", "Snow", "Wind", "Sun"),
                q("Переведи: snow", "снег", "дождь", "туман", "лёд"),
                q("Как сказать «жарко»?", "Hot", "Cold", "Warm", "Wet"),
                q("Переведи: cloudy", "облачно", "ясно", "ветрено", "дождливо"),
                q("Как сказать «холодно»?", "Cold", "Cool", "Hot", "Heat")
            )),
            Lesson("Времена года", listOf(
                q("Как сказать «Моё любимое время года — лето»?", "My favourite season is summer", "My favourite weather is summer", "My summer season favourite", "My favourite summer season"),
                q("Переведи: autumn", "осень", "весна", "зима", "лето"),
                q("Как сказать «Весной тепло»?", "It is warm in spring", "It is warm on spring", "Spring is warm in", "In spring warm it"),
                q("Переведи: winter holidays", "зимние каникулы", "летний отдых", "осенний дождь", "весенний ветер"),
                q("Как сказать «мороз»?", "Frost", "First", "Forest", "Frozen")
            )),
            Lesson("Одежда", listOf(
                q("Как сказать «куртка»?", "Jacket", "Ticket", "Pocket", "Blanket"),
                q("Переведи: scarf", "шарф", "шорты", "шляпа", "свитер"),
                q("Как сказать «обувь»?", "Shoes", "Shorts", "Shirts", "Shovel"),
                q("Переведи: T-shirt", "футболка", "рубашка", "куртка", "платье"),
                q("Как сказать «зонт»?", "Umbrella", "Umberella", "Amberella", "Sunbrella")
            )),
            Lesson("Явления природы", listOf(
                q("Как сказать «гром»?", "Thunder", "Tunder", "Tender", "Thinder"),
                q("Переведи: rainbow", "радуга", "торнадо", "роса", "течение"),
                q("Как сказать «молния»?", "Lightning", "Lighting", "Light", "Lighter"),
                q("Переведи: fog", "туман", "дым", "дождь", "роса"),
                q("Как сказать «Ветрено»?", "It is windy", "It is window", "It is windy rain", "Windy it is")
            ))
        )),

        Course("💬", "Полезные фразы", "Для города, магазина и врача", listOf(
            Lesson("Покупки", listOf(
                q("Как спросить «Сколько это стоит?»", "How much does it cost?", "How many does it cost?", "What much it cost?", "How costs it?"),
                q("Переведи: discount", "скидка", "касса", "чек", "сдача"),
                q("Как сказать «Это слишком дорого»?", "It is too expensive", "It is more expensive", "It very expensive too", "It is expensiver"),
                q("Переведи: Can I pay by card?", "Можно оплатить картой?", "Где касса?", "У вас есть сдача?", "Можно примерить?"),
                q("Как сказать «Я просто смотрю» (в магазине)?", "I'm just looking", "I just look at", "I look just", "I am seeing just")
            )),
            Lesson("В городе", listOf(
                q("Как спросить «Где ближайшее метро?»", "Where is the nearest metro?", "Where is nearest the metro?", "What is the nearest metro?", "When is the nearest metro?"),
                q("Переведи: crossroads", "перекрёсток", "площадь", "проспект", "мост"),
                q("Как сказать «Слева»?", "On the left", "On the right", "At left on", "In left"),
                q("Переведи: square", "площадь", "круг", "переулок", "проспект"),
                q("Как сказать «Мне нужно к центру»?", "I need to get to the centre", "I need get centre", "I must the centre", "Me need to centre")
            )),
            Lesson("Общение", listOf(
                q("Как спросить «Вы говорите по-русски?»", "Do you speak Russian?", "Are you speak Russian?", "Speak you Russian?", "Does you Russian speak?"),
                q("Переведи: Could you repeat, please?", "Повторите, пожалуйста", "Говорите громче, пожалуйста", "Что вы сказали?", "Как это пишется?"),
                q("Как спросить «Как это по-английски?»", "How do you say it in English?", "How you say it English?", "What say it in English?", "When do you say English?"),
                q("Переведи: I don't understand", "Я не понимаю", "Я не слышу", "Я не знаю", "Я не согласен"),
                q("Как крикнуть «Помогите!»", "Help!", "Happy!", "Halt!", "Hello!")
            )),
            Lesson("Здоровье", listOf(
                q("Как сказать «Мне плохо»?", "I feel sick", "I am feeling badly", "I have sick", "Me is sick"),
                q("Переведи: pharmacy", "аптека", "больница", "поликлиника", "врач"),
                q("Как сказать «Вызовите врача»?", "Call a doctor", "Ask a doctor", "Say a doctor", "Look a doctor"),
                q("Переведи: I need a dentist", "Мне нужен стоматолог", "Мне нужен доктор", "Я ищу аптеку", "У меня болит зуб"),
                q("Как сказать «У меня болит голова»?", "I have a headache", "I have a headachely", "I am headache", "I headache have")
            ))
        ))
    )
}
