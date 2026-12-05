# TP 14 — Client SOAP Android Kotlin avec KSOAP

Application **Android en Kotlin** jouant le rôle de client SOAP du service `BanqueWS` (TP 13),
exécutée sur émulateur et interrogeant réellement `10.0.2.2:8081/services/ws`.

## Résultat réel (émulateur Pixel 7 — API 35)

![Comptes via SOAP](screenshots/01-ksoap-comptes.png)

## Fonctionnement

| Bouton | Opération SOAP | Résultat affiché |
|---|---|---|
| **Charger** | `getAllComptes` | liste des comptes + enveloppe SOAP brute |
| **Solde total** | `soldeTotal` | total du solde de la banque |

## Architecture

```
app/src/main/java/ma/emsi/ksoap
├── MainActivity.kt   UI (boutons, réponse SOAP) + coroutines
└── SoapClient.kt     construction de l'enveloppe SOAP 1.1 + POST HTTP
```

> Remarque : l'artefact Maven `com.google.code.ksoap2-android:ksoap2-android:3.6.4`
> n'était pas résolvable dans cet environnement (hors ligne). `SoapClient.kt` reproduit
> donc exactement le rôle de `SoapObject` + `SoapSerializationEnvelope` + `HttpTransportSE` :
> enveloppe SOAP 1.1, en-tête `SOAPAction`, POST sur l'endpoint, réponse XML parsée.

`res/xml/network_security_config.xml` autorise le trafic clair vers `10.0.2.2`.

## Exécution

```bash
# service SOAP (TP 13)
java -jar ms-banque-soap.jar          # http://localhost:8081/services/ws

# application Android
gradle assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n ma.emsi.ksoap/.MainActivity
```
