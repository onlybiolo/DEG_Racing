# Protocollo di rete — Pixel Racer 2D

Versione: **1** (`PROTOCOL_VERSION` in `org.example.server.protocol.Protocol`).
Owner: DEV 1 (Server & Networking). Condiviso con DEV 3 (Client, Rendering & UI).

## Trasporto e framing

- TCP, UTF-8.
- Un messaggio per riga, terminato da `\n`. Un `\r` finale viene ignorato.
- Campi separati da `|`. Dentro un campo `STATE` le entry sono separate da `;` e i valori da `,`.
- Lunghezza massima riga client → server: **256 caratteri**. Oltre, il server chiude la connessione.
- Numeri decimali sempre con punto (`.`), indipendentemente dal locale.

## Flusso di connessione

```
Client                                   Server
  | -- TCP connect ------------------------> |   (slot riservato, o SERVER_FULL + chiusura)
  | -- HELLO|1|<nickname> ------------------> |   (primo messaggio obbligatorio, entro helloTimeout)
  | <----------------------- WELCOME|<id>|1|<tickRate>
  | <----------------- PLAYER_JOINED|<id>|<nick>  (broadcast a tutti, incluso il nuovo giocatore)
  | -- INPUT|<seq>|<w>|<a>|<s>|<d> ... (ripetuto)  |
  | <----------------- STATE|<tick>|...    (30 volte al secondo)
  | -- BYE  (oppure chiusura socket)             |
  | <----------------- PLAYER_LEFT|<id>  (agli altri giocatori)
```

Un client che non ha inviato `HELLO` valido non riceve `STATE`.

## Client → Server

### HELLO
`HELLO|<versione>|<nickname>`
- `versione`: intero, deve essere uguale a `1`.
- `nickname`: regex `[A-Za-z0-9_-]{1,16}`, univoco sul server.

### INPUT
`INPUT|<seq>|<w>|<a>|<s>|<d>`
- `seq`: intero ≥ 0, strettamente crescente. I pacchetti con `seq` non crescente vengono ignorati.
- `w`, `a`, `s`, `d`: `0` (non premuto) oppure `1` (premuto). Stato **corrente** dei tasti, non evento.
- Inviare a frequenza libera (consigliato 30–60 Hz). Se non arriva un INPUT per **300 ms**, il server considera tutti i tasti rilasciati.
- Significato in gioco: `w` acceleratore, `s` freno / retromarcia, `a` sterzo sinistra, `d` sterzo destra.

### BYE
`BYE` — chiusura volontaria.

## Server → Client

### WELCOME
`WELCOME|<playerId>|<versione>|<tickRateHz>`
Risposta a HELLO valido. `playerId` è l'identificativo da usare in STATE. `tickRateHz` è 30.

### STATE
`STATE|<tick>|<id>,<x>,<y>,<angolo>;<id>,<x>,<y>,<angolo>;...`
- Inviato **a ogni tick** (30 Hz) a tutti i giocatori identificati.
- `tick`: contatore crescente del server.
- `id`: `playerId` dell'auto.
- `x`, `y`: posizione in **pixel**, con 2 decimali. Origine in alto a sinistra, X verso destra, Y verso il basso.
- `angolo`: **radianti**, 4 decimali. `0` = muso verso +X. Valori crescenti = rotazione oraria a schermo.
- Lista senza auto: `STATE|<tick>|`.
- Il client non deve assumere che un `id` sia presente in ogni STATE (es. disconnessione in corso).

Il server non invia velocità né stato di drift. Se DEV 3 li vuole per effetti grafici, va aggiunto come estensione (vedi sotto).

### PLAYER_JOINED
`PLAYER_JOINED|<playerId>|<nickname>`

### PLAYER_LEFT
`PLAYER_LEFT|<playerId>`

### ERROR
`ERROR|<codice>|<dettaglio>`

| Codice | Quando | Connessione |
|---|---|---|
| `MALFORMED` | riga non valida, campi mancanti, numero non valido | resta aperta, fino a 10 errori consecutivi |
| `NOT_IDENTIFIED` | primo messaggio diverso da HELLO | chiusa |
| `UNSUPPORTED_VERSION` | HELLO con versione diversa da 1 | chiusa |
| `NICKNAME_TAKEN` | nickname già in uso | chiusa |
| `SERVER_FULL` | limite giocatori raggiunto | chiusa |

Il dettaglio è testo libero per il log: non va usato per logica di programma, solo il codice.

## Estensibilità

- Nuovi comandi: nuovo prefisso in `CMD_*` e nuovo ramo nel parser. Oggi un comando sconosciuto produce `ERROR|MALFORMED`, quindi un client nuovo deve sapere la versione del server prima di usarlo.
- Nuovi campi in STATE: aggiungere **in fondo** a ogni entry. Un client deve leggere i primi 4 campi e ignorare il resto.
- Cambi incompatibili: incrementare `PROTOCOL_VERSION`.

## Garanzie di consegna

- STATE è "latest-wins": se il client è lento, la coda per client (64 messaggi) scarta i più vecchi. Non c'è retransmit. Il client deve interpolare tra stati, non accodarli.
- Il game loop non si blocca mai su I/O di rete.
