# RecipeBox

Android-приложение на **Kotlin + Jetpack Compose + Material 3**: каталог рецептов с поиском по названию и ингредиентам, фильтром по категориям и сортировкой по алфавиту, экран рецепта, сохранённые рецепты и вход по email. Рецепты загружаются из бесплатного API [TheMealDB](https://www.themealdb.com/api.php) через **Retrofit**, сохранённые рецепты хранятся на телефоне, вход — через **Firebase Authentication**. Зависимости собирает **Koin**.

🎬 **Демо-видео (2 минуты):** [ссылка на видео](https://ВСТАВЬТЕ-ССЫЛКУ)

## Возможности
- **Вход и регистрация по email** (Firebase Auth). Понятные сообщения об ошибках: неверный пароль, занятый email, слабый пароль, нет сети. Сессия сохраняется после перезапуска.
- **Каталог**: около 90 рецептов с сервера с фото блюд (Coil), поиск по названию и ингредиенту, категории, сортировка А–Я.
- **Рецепт**: фото, ингредиенты с количеством, пронумерованные шаги, кнопка «Сохранить».
- **Сохранённые**: свои рецепты, хранятся на телефоне.
- **Состояния на каждом экране**: загрузка, ошибка с кнопкой «Повторить», пустой список. Без интернета приложение не падает.
- **Подтверждение необратимых действий**: «Выйти» сначала спрашивает «Выйти из аккаунта?».
- Светлая и тёмная тема.

## Запуск
1. Установите [Android Studio](https://developer.android.com/studio) **Meerkat (2024.3) или новее**.
2. **Open** → папка проекта (в ней лежат `settings.gradle.kts` и `gradlew`).
3. Положите `google-services.json` из Firebase-проекта в папку `app/` (рядом с `app/build.gradle.kts`). Без него сборка остановится на задаче `processDebugGoogleServices`. В консоли Firebase должны быть включены Authentication → Email/Password.
4. **Settings → Build Tools → Gradle → Gradle JDK**: `jbr-21` (подходит JDK 17 или 21). Если Android Studio спросит JVM для Gradle, выберите **JVM 21**.
5. Дождитесь синхронизации Gradle, создайте эмулятор Android API 35 и нажмите ▶ **Run**. Если в эмуляторе нет интернета, сделайте **Device Manager → ⋮ → Cold Boot**.
6. Зарегистрируйтесь: email и пароль от 6 символов.

**Установка из APK:** `./gradlew assembleDebug` → файл `app/build/outputs/apk/debug/app-debug.apk`. Перетащите его на окно эмулятора или выполните `adb install app-debug.apk`.

Тесты: `./gradlew testDebugUnitTest`. Чтобы увидеть ошибку загрузки, включите на эмуляторе режим полёта и нажмите «Повторить».

## Архитектура

MVVM в слоях: экран показывает состояние и отправляет события, ViewModel хранит состояние в `StateFlow`, репозиторий скрывает за интерфейсом, откуда берутся данные. Все объекты создаёт Koin.

```mermaid
flowchart TB
    subgraph View["View — Compose, без состояния"]
        LS["LoginRoute → LoginScreen"]
        RS["RecipesRoute → RecipesScreen"]
        DS["DetailRoute → DetailScreen"]
        SS["SavedRoute → SavedScreen"]
    end
    subgraph VM["ViewModel — StateFlow"]
        LVM["LoginViewModel"]
        SVM["SessionViewModel"]
        RVM["RecipesViewModel"]
        DVM["DetailViewModel"]
    end
    subgraph Domain["Domain — чистый Kotlin"]
        AR["AuthRepository"]
        RR["RecipeRepository"]
        M["Recipe"]
    end
    subgraph Data["Data"]
        ARI["AuthRepositoryImpl"]
        RRI["RecipeRepositoryImpl"]
        API["MealApi (Retrofit + OkHttp)"]
        FS["FavoritesStorage (SharedPreferences)"]
    end
    FB[("Firebase Auth")]
    MDB[("TheMealDB")]
    LS -- "onSignIn / onSignUp" --> LVM
    RS -- "onSearchChange, onCategorySelected, onSortToggle, onFavoriteClick, onRetry" --> RVM
    SS -- "onFavoriteClick, onRetry" --> RVM
    DS -- "onFavoriteClick, onRetry" --> DVM
    RVM -- "uiState" --> RS
    RVM -- "uiState" --> SS
    DVM -- "uiState" --> DS
    LVM -- "uiState" --> LS
    LVM --> AR
    SVM --> AR
    RVM --> RR
    DVM --> RR
    ARI -. "реализует" .-> AR
    RRI -. "реализует" .-> RR
    ARI --> FB
    RRI --> API --> MDB
    RRI --> FS
```

**Koin** (`di/`): `networkModule` — `OkHttpClient`, `Retrofit`, `MealApi` (single); `firebaseModule` — `FirebaseAuth`, `FirebaseFirestore`, `FirebaseAnalytics` (single); `appModule` — репозитории, привязанные к интерфейсам, и ViewModel (`viewModel { }`). Модули запускаются в `RecipeBoxApp` через `startKoin`.

## Скриншоты
Сняты на эмуляторе Pixel 9 (Android 15) с настоящими данными TheMealDB.

| Вход | Каталог | Рецепт | Сохранённые | Выход |
|---|---|---|---|---|
| ![Вход: понятная ошибка слабого пароля](screenshots/login-error.png) | ![Каталог с фото блюд](screenshots/catalogue.png) | ![Рецепт с фото, ингредиентами и шагами](screenshots/recipe.png) | ![Сохранённые рецепты](screenshots/saved.png) | ![Подтверждение выхода](screenshots/signout-dialog.png) |

Состояния загрузки, ошибки и пустого списка рендерят тесты Robolectric и [Roborazzi](https://github.com/takahirom/roborazzi) из настоящих composable-экранов (`ScreenshotTest.kt`) с тестовыми данными из `PreviewData.kt`:

| Загрузка | Ничего не найдено | Ошибка | Нет сохранённых |
|---|---|---|---|
| ![Загрузка](screenshots/recipes-loading.png) | ![Пусто](screenshots/recipes-empty.png) | ![Ошибка](screenshots/recipes-error.png) | ![Нет сохранённых](screenshots/saved-empty.png) |

## Что внутри
Пути Kotlin указаны относительно `app/src/main/java/kz/student/recipebox/`.

| Слой | Файл | Что внутри |
|---|---|---|
| — | `MainActivity.kt` | логи жизненного цикла, `RecipesViewModel` на уровне Activity, NavHost и нижняя навигация |
| — | `RecipeBoxApp.kt` | Application: запускает Koin (`startKoin` с `networkModule`, `firebaseModule` и `appModule`) |
| di | `di/NetworkModule.kt`, `di/AppModule.kt` | Koin-модули: OkHttp, Retrofit, `MealApi` (single); репозиторий, ViewModel |
| domain | `domain/model/Recipe.kt` | `data class Recipe` — модель приложения, без Android и Retrofit |
| domain | `domain/repository/RecipeRepository.kt` | интерфейс: `suspend fun getRecipes(): List<Recipe>`, `getRecipe(id)`, `favoriteIds`, `toggleFavorite(id)` |
| data/remote | `data/remote/MealApi.kt`, `data/remote/MealDto.kt` | запросы к TheMealDB и классы ответа; сам Retrofit собирается в `di/NetworkModule.kt` |
| data/remote | `data/remote/MealApi.kt` | Retrofit-интерфейс: `search.php?f=b` и `lookup.php?i=id` |
| data/remote | `data/remote/MealDto.kt` | API-классы `MealsResponse` и `MealDto` — точная копия JSON сервера |
| data/repository | `data/repository/RecipeRepositoryImpl.kt` | реализует интерфейс: вызывает API и превращает `MealDto` в `Recipe` (`toRecipe()`) |
| data/local | `data/local/FavoritesStorage.kt` | сохранение избранного в SharedPreferences |
| presentation | `presentation/RecipesViewModel.kt` | `sealed RecipesUiState` (Loading / Success / Error), события каталога, `prepareRecipes()` |
| presentation | `presentation/DetailViewModel.kt` | `sealed DetailUiState`, id рецепта из `SavedStateHandle` |
| presentation | `presentation/Routes.kt` | `RecipesRoute`, `SavedRoute`, `DetailRoute` с `collectAsStateWithLifecycle()` |
| presentation | `presentation/Screens.kt` | экраны без состояния: `when (uiState)` и превью всех состояний |
| presentation | `presentation/Components.kt` | 9 собственных компонентов, в том числе `LoadingState` и `ErrorState` с кнопкой «Повторить» |
| presentation | `presentation/PreviewData.kt` | фейковые `UiState` для превью и скриншотов |
| presentation | `presentation/theme/Theme.kt` | светлая и тёмная палитры, типографика, `Spacing` |
| тесты | `app/src/test/…/FakeRecipeRepository.kt` | тот же интерфейс без интернета, `shouldFail` для ошибки |
| тесты | `app/src/test/…/RecipesViewModelTest.kt` | 8 unit-тестов ViewModel |
| тесты | `app/src/test/…/ScreenshotTest.kt` | рендер экранов в PNG |

В `AndroidManifest.xml` добавлено разрешение `android.permission.INTERNET` — без него Retrofit не может выйти в сеть.

## Работа с сетью (Retrofit)

```
Screen  --onRetry-->  ViewModel  --getRecipes()-->  RecipeRepository (интерфейс, domain)
                                                        ▲ реализует
                                                 RecipeRepositoryImpl (data/repository)
                                                        │ api.searchByFirstLetter("b")
                                                 MealApi + Retrofit (data/remote)  ──HTTP──▶  themealdb.com
```

1. **data/remote.** `networkModule` (`di/NetworkModule.kt`) строит Retrofit с адресом `https://www.themealdb.com/api/json/v1/1/` и `GsonConverterFactory`, затем `create(MealApi::class.java)`. `MealApi` описывает запросы через `@GET` и `@Query`, а Retrofit сам пишет их реализацию. Ответ сервера Gson раскладывает в `MealsResponse` → `List<MealDto>`.
2. **data/repository.** `RecipeRepositoryImpl` реализует интерфейс из domain: вызывает API и превращает API-класс в модель (`MealDto.toRecipe()`): 20 полей `strIngredientN`/`strMeasureN` склеиваются в список ингредиентов, длинный текст `strInstructions` делится на шаги.
3. **domain.** `Recipe` и интерфейс `RecipeRepository` — обычный Kotlin, без Retrofit и Android. ViewModel знает только интерфейс, поэтому в тестах его заменяет `FakeRecipeRepository`.
4. **ViewModel.** Состояние начинается с `Loading`. В `viewModelScope.launch` внутри `try` вызывается `repository.getRecipes()` и ставится `Success(...)`; в `catch` ставится `Error(message)`. Нет интернета → `IOException` → «Нет подключения к интернету…».
5. **Screen.** `when (uiState)`: `Loading` → `LoadingState` (спиннер), `Success` → поиск, категории и список (пустой список → `EmptyState`), `Error` → `ErrorState` с сообщением и кнопкой «Повторить».

**Проверка:** запустить приложение → виден список. Выключить Wi-Fi → нажать «Повторить» (или открыть рецепт) → сообщение об ошибке, приложение не падает. Включить Wi-Fi → «Повторить» → список снова на месте.

## Требования SIS 3
| Требование | Где |
|---|---|
| 3+ экрана | каталог, рецепт, сохранённые |
| LazyColumn на 10+ элементов | около 90 `RecipeCard` с сервера в `RecipesScreen` |
| LazyRow | категории в каталоге, бейджи на экране рецепта |
| Scaffold + TopAppBar, кнопка «назад» | `AppTopBar` на всех экранах; «назад» на рецепте и сохранённых |
| Многоточие и пустое состояние | `maxLines` + `TextOverflow.Ellipsis` (длинные названия с сервера, например Beef Banh Mi Bowls…), `EmptyState` |
| Image с contentDescription | `DishImage` → `R.drawable.dish` |
| Своя палитра, без цветов и размеров шрифта в экранах | только `Theme.kt` |
| Единые отступы | `Spacing` (4, 8, 16, 24 dp) |
| Тёмная тема | `DarkColors`, скриншоты выше |
| Элементы ≥ 48 dp | `Spacing.touch` у всех кнопок и чипов |
| 3+ переиспользуемых компонента, превью (в том числе тёмные) | `Components.kt`, `Screens.kt` |
| data class + список | `Recipe`, список приходит из `RecipeRepository` |
| Navigation Compose, id как аргумент | `detail/{id}` с `NavType.IntType` |
| `remember` + `mutableStateOf` | раскрытие ингредиентов в `DetailScreen` |
| Бонусы | нижняя навигация, `AnimatedVisibility` |

## От макетов к приложению
Макеты в `design/` — цифровые схемы с подписанными блоками (Scaffold, TopAppBar, LazyColumn, LazyRow, Card, Row, Column, Image, Text). Структура в приложении совпадает: каталог — Card с Image и Column, поиск, LazyRow категорий, RecipeCard (Card → Row → Image + Column); рецепт — изображение, бейджи в LazyRow, раскрываемые ингредиенты, шаги, кнопка сохранения; сохранённые — те же RecipeCard или EmptyState.

Отличия от эскизов: у каждого экрана появились состояния загрузки и ошибки (SIS 4), а кнопка сортировки стала текстовой кнопкой рядом с заголовком.

## SIS 7, часть 1: Firebase + Koin + вход по email

Пути указаны относительно `app/src/main/java/kz/student/recipebox/`.

| Шаг | Где в коде | Что сделано |
|---|---|---|
| 1. Firebase подключён | `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, `app/google-services.json` | плагин `com.google.gms.google-services`, Firebase BoM, auth / firestore / messaging / analytics без `-ktx`, `kotlinx-coroutines-play-services` для `.await()` |
| 2. Firebase через Koin | `di/FirebaseModule.kt`, `di/AppModule.kt`, `RecipeBoxApp.kt` | `firebaseModule`: `single { Firebase.auth }`, `single { Firebase.firestore }`, `single { Firebase.analytics }`; `AuthRepositoryImpl(get())` получает `FirebaseAuth` через конструктор; `startKoin` с `networkModule, firebaseModule, appModule`. Только `FirebaseModule.kt` обращается к `Firebase.*` |
| 3. Вход и регистрация | `domain/repository/AuthRepository.kt`, `data/repository/AuthRepositoryImpl.kt`, `presentation/LoginViewModel.kt`, `presentation/AuthErrors.kt`, `presentation/LoginScreen.kt` | кнопки «Войти» и «Создать аккаунт»; ошибки Firebase переводятся в понятный текст (`toUserMessage()`), сырой `e.message` не показывается; во время загрузки кнопки отключены |
| Сессия | `presentation/SessionViewModel.kt`, `MainActivity.kt` | стартовый экран: `if (isSignedIn) "recipes" else "login"`; кнопка «Выйти» в верхней панели каталога возвращает на экран входа |

Ошибки входа: слабый пароль (проверяется первым, это подкласс `FirebaseAuthInvalidCredentialsException`), неверный email или пароль, неверный формат email, email уже занят, нет сети, слишком много попыток.

## SIS 6: внедрение зависимостей через Koin

Главная идея: класс **просит** то, что ему нужно, в конструкторе, а не создаёт сам. Всё создаёт Koin, в одном месте.

| Требование | Где в коде |
|---|---|
| 1. Application со `startKoin`, зарегистрирован в манифесте | `RecipeBoxApp.kt` (`androidLogger()`, `androidContext(...)`, `modules(networkModule, appModule)`), `AndroidManifest.xml`: `android:name=".RecipeBoxApp"` |
| 2. Два модуля по слоям в пакете `di/` | `di/NetworkModule.kt` (сеть), `di/AppModule.kt` (данные и ViewModel) |
| 3. Сетевые объекты — `single` | `OkHttpClient` (с `HttpLoggingInterceptor`), `Retrofit`, `MealApi` — по одному на всё приложение |
| 4. Репозиторий через интерфейс | `single<RecipeRepository> { RecipeRepositoryImpl(get(), get()) }`: ViewModel видит только `RecipeRepository` |
| 5. Внедрение через конструктор | `RecipeRepositoryImpl(api: MealApi, storage: FavoritesStorage)`, `RecipesViewModel(repository)`, `DetailViewModel(savedStateHandle, repository)` |
| 6. ViewModel из Koin | `viewModel { ... }` в `di/AppModule.kt`; в экранах `koinViewModel()` (`presentation/Routes.kt`); `ViewModelProvider.Factory` удалены |
| 7. Ничего не создаётся вручную | `RetrofitClient` удалён; в ViewModel и composable нет `Repository()` и `ViewModel()` |

`RecipesViewModel` общий для каталога и «Сохранённых», поэтому `koinViewModel(viewModelStoreOwner = activity)` хранит его в Activity: на обеих вкладках одинаковые поиск, категория и избранное, и он переживает поворот экрана. `DetailViewModel` свой у каждого открытого рецепта, `id` приходит через `SavedStateHandle`.

## SIS 5: загрузка данных через Retrofit

Пути указаны относительно `app/src/main/java/kz/student/recipebox/`.

| Шаг задания | Где в коде | Что сделано |
|---|---|---|
| 1. Подключение к API | `di/NetworkModule.kt`, `data/remote/MealApi.kt`, `data/remote/MealDto.kt` | `Retrofit.Builder()` с `BASE_URL = https://www.themealdb.com/api/json/v1/1/` и `GsonConverterFactory`, затем `create(MealApi::class.java)`. `MealDto` повторяет JSON сервера |
| 2. Получение данных | `data/repository/RecipeRepositoryImpl.kt` | реализует `RecipeRepository`, вызывает `api.searchByFirstLetter("b")` и переводит `MealDto` в `Recipe` (`toRecipe()`) |
| 3. Domain | `domain/model/Recipe.kt`, `domain/repository/RecipeRepository.kt` | модель `Recipe` и интерфейс с `suspend fun getRecipes(): List<Recipe>`; без Retrofit и без Android |
| 4. ViewModel | `presentation/RecipesViewModel.kt` | состояние начинается с `Loading`; в `viewModelScope.launch` + `try` → `Success(recipes)`, в `catch` → `Error(message)`; `onRetry()` повторяет загрузку |
| 5. Экран | `presentation/Screens.kt`, `presentation/Components.kt` | `when (uiState)`: `Loading` → `CircularProgressIndicator`, `Success` → список, `Error` → сообщение и кнопка «Повторить» |
| 6. Проверка | `AndroidManifest.xml` | разрешение `android.permission.INTERNET`; без интернета показывается «Нет подключения к интернету…», приложение не падает |

Репозиторий создаёт Koin один раз (`single<RecipeRepository> { RecipeRepositoryImpl(get(), get()) }` в `di/AppModule.kt`): это единственное место, где выбирается настоящая реализация.

## Архитектура (SIS 4)

MVVM с однонаправленным потоком данных: события идут вверх к ViewModel, состояние спускается вниз к экрану. План, сделанный до кода, — `design/architecture.md`.

```mermaid
flowchart TB
    subgraph View["View: Screens.kt + Routes.kt"]
        LR["RecipesRoute → RecipesScreen"]
        SR["SavedRoute → SavedScreen"]
        DR["DetailRoute → DetailScreen"]
    end
    subgraph VM["ViewModel"]
        RVM["RecipesViewModel<br/>StateFlow&lt;RecipesUiState&gt;"]
        DVM["DetailViewModel<br/>StateFlow&lt;DetailUiState&gt;"]
    end
    REPO["RecipeRepository (domain, интерфейс)<br/>getRecipes(), getRecipe(id), toggleFavorite(id), favoriteIds"]
    IMPL["RecipeRepositoryImpl (data/repository)"]
    API["MealApi + Retrofit (data/remote)<br/>themealdb.com"]
    IMPL -- "реализует" --> REPO
    IMPL --> API
    LR -- "onSearchChange, onCategorySelected, onSortToggle, onFavoriteClick, onRetry" --> RVM
    SR -- "onFavoriteClick, onRetry" --> RVM
    DR -- "onFavoriteClick, onRetry" --> DVM
    RVM -- "uiState" --> LR
    RVM -- "uiState" --> SR
    DVM -- "uiState" --> DR
    RVM --> REPO
    DVM --> REPO
    REPO -- "favoriteIds" --> RVM
    REPO -- "favoriteIds" --> DVM
```

| Слой | Файлы | Ответственность |
|---|---|---|
| Domain | `domain/model/Recipe.kt`, `domain/repository/RecipeRepository.kt` | модель и интерфейс репозитория, чистый Kotlin |
| Data | `data/remote/*`, `data/repository/RecipeRepositoryImpl.kt`, `data/local/FavoritesStorage.kt` | Retrofit-запросы, превращение `MealDto` в `Recipe`, избранное |
| ViewModel | `presentation/RecipesViewModel.kt`, `presentation/DetailViewModel.kt` | приватный `MutableStateFlow`, публичный `StateFlow`, Loading → Success / Error, поиск/фильтр/сортировка через `copy()` |
| View | `presentation/Routes.kt`, `presentation/Screens.kt`, `presentation/Components.kt` | Route собирает состояние, Screen только рисует `uiState` и вызывает лямбды |

`RecipesUiState` — sealed interface: `Loading`, `Success` и `Error(message)`; «пусто» — это `Success` с пустым `recipes`. Пять действий: поиск, категория, сортировка, сохранение, повтор. Поиск, категория, сортировка и сохранённые рецепты живут во ViewModel и репозитории, поэтому переживают поворот экрана.

### Путь одного клика
Пользователь нажимает категорию «Beef» в `RecipesScreen` (`presentation/Screens.kt`). `CategoryChip` вызывает лямбду `onCategorySelected("Beef")`. В `RecipesRoute` (`presentation/Routes.kt`) эта лямбда равна `viewModel::onCategorySelected`, поэтому вызывается `RecipesViewModel.onCategorySelected()` (`presentation/RecipesViewModel.kt`). Функция через `updateSuccess { it.copy(selectedCategory = category, recipes = prepareRecipes(allRecipes, it.searchQuery, category, it.sortByName)) }` создаёт новый `Success`. `StateFlow` выдаёт его, `collectAsStateWithLifecycle()` в `RecipesRoute` получает новое состояние, Compose перерисовывает `RecipesScreen`, и в списке остаются только блюда из говядины.

### Поворот экрана: Activity и ViewModel
Как проверить: фильтр в Logcat `tag:MainActivity | tag:RecipesViewModel`, затем повернуть эмулятор. `MainActivity` пишет в лог каждый шаг жизненного цикла (`onPause` → `onStop` → `onDestroy (isChangingConfigurations = true)` → `onCreate` …), а `RecipesViewModel` не пишет `onCleared` и не загружает рецепты заново.

**Почему Activity пересоздалась, а ViewModel нет.** При повороте меняется конфигурация, и Android уничтожает Activity, чтобы создать её заново с новыми размерами и ресурсами. ViewModel хранится в `ViewModelStore`, который переживает смену конфигурации: новая Activity получает тот же объект. Поэтому список рецептов, поиск и выбранная категория остаются на месте и не загружаются из сети повторно. ViewModel очищается (`onCleared`) только когда экран закрывают насовсем.

### Бонусы SIS 4
- `DetailViewModel` получает id через `SavedStateHandle`.
- Unit-тесты `RecipesViewModelTest`: загрузка, фильтр, поиск по ингредиенту, пустой результат, сортировка, ошибка, сохранение.
