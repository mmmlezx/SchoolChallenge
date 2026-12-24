package ru.schoolchallenge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Общая перемешанная колода для мира: каждый вопрос выдаётся один раз,
 * пока колода не закончится. Затем колода перемешивается заново.
 */
public final class QuestionBank {
    private static final List<Question> MASTER_DECK = buildDeck();
    private static final List<Question> deck = new ArrayList<>();
    private static int nextIndex = 0;

    static {
        refill();
    }

    private QuestionBank() {}

    public static synchronized Question next() {
        if (nextIndex >= deck.size()) refill();
        return deck.get(nextIndex++);
    }

    public static int size() {
        return MASTER_DECK.size();
    }

    private static void refill() {
        deck.clear();
        deck.addAll(MASTER_DECK);
        Collections.shuffle(deck);
        nextIndex = 0;
    }

    private static List<Question> buildDeck() {
        List<Question> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        // Более тысячи примеров на сложение и вычитание.
        for (int a = 12; a <= 45; a++) {
            for (int b = 11; b <= 40; b++) {
                addMath(result, seen, a + " + " + b + " = ?", a + b, 1);
                if (a > b) addMath(result, seen, a + " − " + b + " = ?", a - b, 1);
            }
        }

        // Уникальные примеры на умножение.
        for (int a = 2; a <= 30; a++) {
            for (int b = 2; b <= 30; b++) {
                addMath(result, seen, a + " × " + b + " = ?", a * b,
                    (a >= 12 || b >= 12) ? 2 : 1);
            }
        }

        // Деление без остатка.
        for (int divisor = 2; divisor <= 20; divisor++) {
            for (int quotient = 3; quotient <= 42; quotient++) {
                addMath(result, seen, (divisor * quotient) + " ÷ " + divisor + " = ?",
                    quotient, quotient >= 20 ? 2 : 1);
            }
        }

        // Квадраты чисел и проценты.
        for (int n = 2; n <= 50; n++) {
            addMath(result, seen, "Чему равен квадрат числа " + n + "?", n * n,
                n >= 15 ? 3 : 2);
        }
        for (int n = 20; n <= 200; n += 5) {
            addMath(result, seen, "Сколько составляет 10% от " + n + "?", n / 10, 2);
            addMath(result, seen, "Сколько составляет 25% от " + n + "?", n / 4, 2);
        }

        // Дополнительные школьные вопросы по разным предметам.
        addFact(result, seen, "Какая планета ближе всего к Солнцу?",
            new String[]{"Венера", "Марс", "Меркурий", "Земля"}, 2, 1);
        addFact(result, seen, "Какой газ необходим человеку для дыхания?",
            new String[]{"Азот", "Кислород", "Водород", "Гелий"}, 1, 1);
        addFact(result, seen, "Сколько градусов в прямом угле?",
            new String[]{"45°", "60°", "90°", "180°"}, 2, 1);
        addFact(result, seen, "Как называется столица Франции?",
            new String[]{"Рим", "Мадрид", "Берлин", "Париж"}, 3, 1);
        addFact(result, seen, "Какой химический символ у кислорода?",
            new String[]{"O", "H", "C", "N"}, 0, 1);
        addFact(result, seen, "Какой орган перекачивает кровь по организму?",
            new String[]{"Лёгкие", "Печень", "Сердце", "Желудок"}, 2, 1);
        addFact(result, seen, "Как называется процесс превращения воды в пар?",
            new String[]{"Замерзание", "Испарение", "Плавление", "Конденсация"}, 1, 2);
        addFact(result, seen, "В каком году началась Первая мировая война?",
            new String[]{"1905", "1914", "1917", "1939"}, 1, 2);
        addFact(result, seen, "Какой материк самый большой по площади?",
            new String[]{"Африка", "Европа", "Австралия", "Евразия"}, 3, 2);
        addFact(result, seen, "Какая часть речи обозначает действие?",
            new String[]{"Существительное", "Прилагательное", "Глагол", "Наречие"}, 2, 2);
        addFact(result, seen, "Чему равна сумма углов треугольника?",
            new String[]{"90°", "180°", "270°", "360°"}, 1, 2);
        addFact(result, seen, "Какой газ преобладает в атмосфере Земли?",
            new String[]{"Кислород", "Углекислый газ", "Азот", "Водород"}, 2, 2);
        addFact(result, seen, "Как называется деление клетки с образованием двух одинаковых клеток?",
            new String[]{"Мейоз", "Митоз", "Оплодотворение", "Фотосинтез"}, 1, 3);
        addFact(result, seen, "Как называется прибор для измерения температуры?",
            new String[]{"Барометр", "Термометр", "Компас", "Микроскоп"}, 1, 1);
        addFact(result, seen, "Какой океан самый большой?",
            new String[]{"Атлантический", "Индийский", "Северный Ледовитый", "Тихий"}, 3, 1);
        addFact(result, seen, "Как называется самая длинная параллель Земли?",
            new String[]{"Тропик", "Экватор", "Меридиан", "Полярный круг"}, 1, 2);
        addFact(result, seen, "Кто написал роман «Дубровский»?",
            new String[]{"Лермонтов", "Пушкин", "Гоголь", "Толстой"}, 1, 2);
        addFact(result, seen, "Как называется часть слова без окончания?",
            new String[]{"Приставка", "Суффикс", "Основа", "Корень"}, 2, 2);
        addFact(result, seen, "Какое число является простым?",
            new String[]{"21", "27", "29", "33"}, 2, 2);
        addFact(result, seen, "Какой металл жидкий при комнатной температуре?",
            new String[]{"Железо", "Медь", "Ртуть", "Алюминий"}, 2, 2);
        addFact(result, seen, "Как называется переход вещества из твёрдого состояния в жидкое?",
            new String[]{"Испарение", "Плавление", "Конденсация", "Кристаллизация"}, 1, 2);
        addFact(result, seen, "Сколько минут в одном часе?",
            new String[]{"30", "45", "60", "90"}, 2, 1);
        addFact(result, seen, "Как называется линия, делящая Землю на Северное и Южное полушария?",
            new String[]{"Нулевой меридиан", "Экватор", "Тропик Рака", "Ось Земли"}, 1, 2);
        addFact(result, seen, "Какой язык программирования используют для модов Minecraft Java?",
            new String[]{"Java", "HTML", "SQL", "CSS"}, 0, 1);
        addFact(result, seen, "Как называется сила, притягивающая тела к Земле?",
            new String[]{"Трение", "Упругость", "Сила тяжести", "Архимедова сила"}, 2, 2);
        addFact(result, seen, "Какой материк называют самым жарким?",
            new String[]{"Европа", "Африка", "Антарктида", "Северная Америка"}, 1, 1);
        addFact(result, seen, "Как называется число под дробной чертой?",
            new String[]{"Числитель", "Знаменатель", "Множитель", "Делимое"}, 1, 2);
        addFact(result, seen, "Какое небесное тело является естественным спутником Земли?",
            new String[]{"Марс", "Солнце", "Луна", "Венера"}, 2, 1);
        addFact(result, seen, "Как называется наука о живых организмах?",
            new String[]{"Геология", "Биология", "Астрономия", "Физика"}, 1, 1);
        addFact(result, seen, "Какой знак ставится в конце вопросительного предложения?",
            new String[]{"Точка", "Запятая", "Вопросительный знак", "Двоеточие"}, 2, 1);
        addFact(result, seen, "Как называется процесс, при котором растения используют свет для создания питательных веществ?",
            new String[]{"Дыхание", "Фотосинтез", "Испарение", "Брожение"}, 1, 3);
        addFact(result, seen, "Сколько сторон у шестиугольника?",
            new String[]{"5", "6", "7", "8"}, 1, 1);
        addFact(result, seen, "Как называется столица Японии?",
            new String[]{"Пекин", "Сеул", "Токио", "Бангкок"}, 2, 2);
        addFact(result, seen, "Какой прибор помогает ориентироваться по сторонам света?",
            new String[]{"Термометр", "Компас", "Барометр", "Секундомер"}, 1, 1);
        addFact(result, seen, "Как называется единица измерения силы?",
            new String[]{"Джоуль", "Ватт", "Ньютон", "Паскаль"}, 2, 3);
        addFact(result, seen, "Какое число обозначает римская цифра X?",
            new String[]{"5", "10", "50", "100"}, 1, 1);

        return result;
    }

    private static void addMath(List<Question> out, Set<String> seen,
                                String text, int answer, int difficulty) {
        if (!seen.add(text)) return;

        List<Integer> choices = new ArrayList<>();
        choices.add(answer);
        ThreadLocalRandom random = ThreadLocalRandom.current();

        while (choices.size() < 4) {
            int offset = random.nextInt(1, 15);
            int candidate = random.nextBoolean()
                ? answer + offset
                : Math.max(0, answer - offset);
            if (!choices.contains(candidate)) choices.add(candidate);
        }

        Collections.shuffle(choices);
        String[] options = choices.stream().map(String::valueOf).toArray(String[]::new);
        out.add(new Question(text, options, choices.indexOf(answer), difficulty));
    }

    private static void addFact(List<Question> out, Set<String> seen,
                                String text, String[] options, int correct, int difficulty) {
        if (seen.add(text)) {
            out.add(new Question(text, options, correct, difficulty));
        }
    }
}
