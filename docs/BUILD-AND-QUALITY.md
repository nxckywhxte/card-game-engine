# Сборка, качество и документация программного интерфейса

- **Проект и группа:** `card-game-engine`, группа `io.github.nxckywhxte`, корневой пакет `io.github.nxckywhxte.card.game.engine`.
- **Версии:** Java 25 (`languageVersion.set(JavaLanguageVersion.of(25))`), Gradle 9.9.4, централизованные версии в `gradle/libs.versions.toml`.
- **Подключаемые модули `build-logic`:**
  - `io.github.nxckywhxte.card.game.engine.java-conventions` — кодировка UTF-8, строгие флаги компиляции, запрет нетипизированных обращений и небезопасных приведений.
  - `io.github.nxckywhxte.card.game.engine.documentation-conventions` — генерация документации с русской локалью и UTF-8, проверка без ошибок и предупреждений.
  - `io.github.nxckywhxte.card.game.engine.architecture-guard` — контроль направленности зависимостей и проверка отсутствия несанкционированных мониторов синхронизации в прикладном ядре.
- **Публикация:** воспроизводимая сборка артефактов `io.github.nxckywhxte:card-game-engine-core-api`, `io.github.nxckywhxte:card-game-engine-runtime`, `io.github.nxckywhxte:card-game-engine-rules-support`, `io.github.nxckywhxte:card-game-engine-testing-kit` и модулей эталонных игр.
- **Чек-лист готовности документации к слиянию:**
  - Все файлы сохранены в кодировке UTF-8, ссылки и пути актуальны, блоки разметки корректно закрыты.
  - Терминология и запреты согласованы во всех документах.
  - Отсутствуют сокращения и непереведённые шаблонные формулировки.