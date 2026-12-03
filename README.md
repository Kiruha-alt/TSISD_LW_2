# Deposit Calculator

Учебный проект лабораторной работы № 2 по дисциплине «Инструменты и средства
разработки сценариев в системах непрерывной интеграции».

Один и тот же Java-код (калькулятор банковских вкладов) собирается тремя
независимыми инструментами: Apache Ant, Apache Maven и Gradle. Бизнес-логика
не содержит кода сборки — это ключевой принцип работы.

## Структура

```
deposit-calculator/
├── src/
│   ├── main/java/by/student/deposit/
│   │   ├── model/Deposit.java          # модель вклада, валидация
│   │   ├── service/DepositCalculator.java  # расчёты и отчёт
│   │   └── Main.java                   # точка входа
│   └── test/java/by/student/deposit/
│       └── DepositCalculatorTest.java  # 13 тестов JUnit 5
├── lib/                                # JAR JUnit 5 для сценария Ant
├── config/checkstyle/checkstyle.xml    # правила статического анализа
├── build.xml                           # сборка Ant
├── pom.xml                             # сборка Maven
├── settings.gradle, build.gradle       # сборка Gradle
└── .github/workflows/maven.yml         # CI в GitHub Actions
```

## Версии инструментов

| Инструмент | Версия |
|---|---|
| JDK | 17 (проверено также на 21 с `--release 17`) |
| Apache Ant | 1.10.18 |
| Apache Maven | 3.9.6 |
| JUnit | 5.14.4 |
| Maven Surefire | 3.6.0 |
| Gradle | 9.8.2 (Wrapper) |

## Ant

```bash
ant -p          # список targets
ant clean
ant compile
ant test        # JUnit 5 через <junitlauncher>
ant report      # HTML-отчёт: build/reports/html/index.html
ant jar
ant run
ant all         # clean + отчёт + JAR
```

JUnit 5 для Ant требует, чтобы в `lib/` лежали JAR платформы JUnit, а в
`ANT_HOME/lib` присутствовал `ant-junitlauncher.jar`. Тесты запускаются
задачей `<junitlauncher>`; XML-результаты создаёт слушатель
`<listener type="legacy-xml"/>`, их затем агрегирует `<junitreport>`.

## Maven

```bash
mvn clean verify          # compile → test → package → checkstyle → jacoco
mvn surefire-report:report # HTML: target/site/surefire-report.html
```

Жизненный цикл: `clean → validate → compile → test-compile → test → package →
verify`. `dependency` — библиотека (JUnit), `plugin` — исполнитель операций
жизненного цикла (compiler, surefire, jar, checkstyle, jacoco).

## Gradle Wrapper

```bash
gradlew.bat build   # Windows
gradlew.bat test
gradlew.bat run
./gradlew build     # Linux/macOS
```

HTML-отчёт Gradle: `build/reports/tests/test/index.html`.

Gradle использует toolchain 17. Если JDK 17 не установлен в стандартный каталог,
его путь задаётся в пользовательском файле `%USERPROFILE%\.gradle\gradle.properties`:

```properties
org.gradle.java.installations.paths=C:\\Users\\kiwiw\\jdk17.0.21_1
```

Начиная с Gradle 9 лаунчер платформы JUnit нужно подключать явно — в
`build.gradle` для этого есть `testRuntimeOnly 'org.junit.platform:junit-platform-launcher'`.

## Кодировка консоли Windows

Исходники и отчёты в UTF-8. Перед запуском в cmd/PowerShell:

```bash
chcp 65001
```

Иначе кириллица в консоли превращается в `?` (см. таблицу типичных ошибок
в методичке).

## Репозиторий и CI

Проект размещён в публичном репозитории:
https://github.com/Kiruha-alt/TSISD_LW_2

Workflow `.github/workflows/maven.yml` запускается при push и pull request в
ветку `main`: устанавливает JDK 17 (Temurin), выполняет `mvn -B clean verify`
и сохраняет `target/surefire-reports` артефактом `surefire-reports` — в том
числе при падении тестов, благодаря `if: always()`.
