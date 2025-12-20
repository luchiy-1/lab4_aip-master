# Описание проекта

Данное десктопное приложение представляет собой программу «ЖЭС» для управления услугами района. Приложение построено на Java (Swing). Представлена реализация как Java-проектом, так и исполняемым файлом (.exe / .msi, собирается через jpackage) — для запуска на ПК без установленной JRE.

# Функциональные возможности
## Управление тарифами:

- Добавление новой услуги (диалог «Добавить»)

- Редактирование существующей услуги (диалог «Изменить»)

- Удаление услугу

- Отображение всех тарифов в таблице (сортировка по клику по заголовку)

- Защита от дубликатов (точно такое же название услуги,id не добавляется)

## Импорт / экспорт

- Импорт тарифов из CSV (UTF-8; разделитель)

- Экспорт тарифов в CSV (UTF-8 с BOM — корректно открывается в Excel)

## Расчёты

- Средняя итоговая стоимосить всех услуг

- Общая сумма итоговых услуг


## Проверки и устойчивость

- Валидация ФИО/цены/id (ServiceManager)

- Предметные ошибки через ServiceException (показываются в диалогах)

- В таблице числа сортируются как числа (за счёт getColumnClass())

# Структура проекта
src/  
├── zhes/  
│    &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;├── model/&nbsp;&nbsp;&nbsp;&nbsp;Service, ServiceType
\
│    &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;├── service/&nbsp;&nbsp;&nbsp;&nbsp;ServiceManager, ServiceException
\
│    &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;├── io/&nbsp;&nbsp;&nbsp;&nbsp;CsvIO
\
└──&nbsp;&nbsp;├── ui/&nbsp;&nbsp;&nbsp;&nbsp;MainFrame, ServiceFormDialog, ServiceTableModel


# Требования для запуска через .jar

JDK 17+ (JavaFX не требуется — используется Swing)

Собрать исполняемый JAR (в IntelliJ IDEA: Build → Build Artifacts → JAR → From modules with dependencies…, указать Main class: zhes.ui.MainApp)
