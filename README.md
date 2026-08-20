# EventShow

Aplicativo Android de venda de ingressos para eventos, escrito em Kotlin com
Jetpack Compose. Projeto de estudo: os eventos são mocados e o pagamento por
boleto é simulado.

## Funcionalidades

- Login por e-mail/senha e com conta Google (Firebase Authentication)
- Lista de eventos em tempo real (Firebase Realtime Database)
- Detalhe do evento com geração de boleto simulada
- Histórico de compras e código de acesso ao evento
- Mapa dos eventos com OpenStreetMap (sem chave de API)

## Stack

- Kotlin, Jetpack Compose (Material 3), Navigation Compose
- ViewModel + StateFlow, coroutines
- Firebase Auth (Credential Manager para o login Google) e Realtime Database
- osmdroid (OpenStreetMap)
- Gradle com Kotlin DSL e version catalog

## Configuração

O projeto compila com o Android Studio atual (AGP 9.x, SDK 37).

### 1. Firebase

1. Crie um projeto no [console do Firebase](https://console.firebase.google.com/).
2. Registre o app Android com o pacote `br.com.valmir.eventshow` e adicione o
   SHA-1 do seu keystore de debug (necessário para o login Google):

   ```
   ./gradlew signingReport
   ```

3. Baixe o `google-services.json` e salve em `app/google-services.json`.
   O arquivo é ignorado pelo git — cada máquina usa o seu.
4. Em **Authentication → Sign-in method**, ative **E-mail/senha** e **Google**.

### 2. Realtime Database

1. Crie o database no console do Firebase.
2. Importe o arquivo [`firebase/events-seed.json`](firebase/events-seed.json)
   na raiz do database (⋮ → *Importar JSON*).

### 3. Rodar

```
./gradlew installDebug
```

O mapa não precisa de configuração: os tiles vêm do OpenStreetMap.

## Autor

Valmir de Barros Pedro — valmirpsn@gmail.com
