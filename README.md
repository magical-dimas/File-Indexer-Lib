# Индексатор текстовых файлов

Библиотека для индексации текстовых файлов по словам с поддержкой многопоточного доступа, отслеживания изменений на диске и расширяемого механизма разбиения текста.

Требования

    Java 11 или выше (рекомендуется OpenJDK 11+)

    Gradle (проект содержит Gradle Wrapper, поэтому отдельная установка не требуется)

# Шаги для сборки проекта в IntellijIdea

Склонируйте репозиторий

    git clone https://github.com/magical-dimas/File-Indexer-Lib.git

Импортируйте проект

    File -> New -> Project from Existing Sources -> выберите корневую папку -> выберите Gradle -> Finish.

Запуск

    Для тестовой программы: найдите класс Main в модуле app, кликните правой кнопкой → Run.
    Для тестов: найдите класс IndexServiceTest, кликните правой кнопкой → Run.

Сборка

    Используйте встроенную панель Gradle (View -> Tool Windows -> Gradle), выполните задачи clean, build.


# Шаги для сборки проекта в командной строке

Склонируйте репозиторий

    git clone https://github.com/magical-dimas/File-Indexer-Lib.git

Соберите проект

    # Windows
    gradlew clean build

После успешной сборки в каталогах lib/build/libs/ и app/build/libs/ появятся JAR-файлы:

    lib-1.0.0.jar – библиотека
    app-1.0.0.jar – консольное приложение

Запуск консольного приложения из корня проекта

    java -cp "app/build/libs/app-1.0.0.jar;lib/build/libs/lib-1.0.0.jar" com.mystical_mage.indexer.app.Main

Для запуска тестов из консоли введите команду

    gradlew :lib:test

# Интерфейс тестового приложения

После запуска отображается приглашение >. 
Доступны следующие команды:

    add <путь>      Добавить файл или каталог в индекс (рекурсивно, только .txt файлы).
    remove <путь>	Удалить файл или каталог из индекса.
    search <слово>	Найти файлы, содержащие указанное слово (регистронезависимо).
    exit	        Выйти из программы.

Пример сеанса:

    > add C:\Documents\books
    Added: C:\Documents\books
    > search java
    Files containing 'java':
    C:\Documents\books\programming.txt
    C:\Documents\books\java\intro.txt
    > remove C:\Documents\books\java
    Removed: C:\Documents\books\java
    > search java
    Files containing 'java':
    C:\Documents\books\programming.txt
    > exit

# Применение библиотеки и представленный API

Использование библиотеки в проекте
1. Подключите JAR-файл

Скопируйте lib/build/libs/lib-1.0.0.jar в ваш проект и добавьте в classpath.
2. Пример кода 


    import com.mystical_mage.indexer.Indexer;
    import com.mystical_mage.indexer.splitter.SimpleFileSplitter;
    import com.mystical_mage.indexer.watcher.FileWatcherPeriodic;

    import java.nio.file.Path;
    import java.util.Set;

    public class Example {
    public static void main(String[] args) {
    Indexer index = new Indexer(
    new SimpleFileSplitter(),
    new FileWatcherPeriodic(5)  // проверка изменений каждые 5 секунд
    );

        index.addPath(Path.of("/home/user/docs"));
        Set<String> files = index.search("hello");
        files.forEach(System.out::println);

        index.shutdown();
    }
    }

3. Расширение функциональности

При необходимости возможно реализовать свою реализацию FileSplitter для применения более сложных способов разбиения. Также возможна иная реализация FileWatcher с иной логикой слежения за файлами.

4. API

Библиотека предлагает класс Indexer для функционала индексации файлов. При создании индексатора ему в конструктор подаются объекты, реализующие интерфейсы FileWatcher и FileSplitter. Библиотека предоставляет их реализацию в виде FileWatcherPeriodic и SimpleFileSplitter. Indexer предлагает следующие публичные методы:

    boolean addPath(Path path) - добавляет в индекс файл, возвращает true, если переданный файл существует и может быть добавлен в индекс

    boolean removePath(Path path) - удаляет файл из индекса, возвращает true, если файл в индексе изначально присутствовал

    Set<String> search(String word) - выполняет поиск файлов, содержащих заданное слово в индексе, возвращает набор путей файлов в строковом представлении

    void shutdown() - завершает работу FileWatcher, должна быть использована перед завершением программы

# Внимание

    Данная библиотека не предоставляет инструментов для сохранения состояния индекса после завершения программы.

    Отслеживание изменений работает с периодом, указанным в конструкторе FileWatcherPeriodic (по умолчанию 5 секунд). Однако стоит отметить, что при особо больших размерах индекса задержка может быть значительно больше ожидаемой.

    Библиотека и тестовое приложение стабильно работают с латиницей. Исправная работа с кирилицей и прочими видами символов не гарантирована.