# Url Shortener

Base inicial do projeto Android seguindo o `constitution.md` em módulo único com Clean Architecture por pacotes.

## Estrutura principal

- `data/`: Ktor client, DTOs, API e `UrlRepositoryImpl`
- `domain/`: entidades, exceções, contrato de repositório e use cases
- `presentation/`: Activity, Compose UI, ViewModel e `UiState`
- `di/`: módulos Koin

## Decisões desta base

- Ktor Client com `ContentNegotiation` + `kotlinx.serialization`
- Logging do Ktor ativo apenas em debug
- Cache apenas em memória dentro de `UrlRepositoryImpl`
- `ShortenerUiState` imutável com UDF
- Testes cobrindo sucesso, campo vazio, erro 404 e Compose UI sem HTTP real

## URL base configurada

A URL base inicial está em `app/build.gradle.kts` via `BuildConfig.API_BASE_URL`.

## Comandos úteis

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
./gradlew assembleDebug
```

