# Lezione 1 · Discorso

Testo da dire in aula per `lecture-1.md`. Una sezione per ogni slide. Le righe in corsivo tra parentesi quadre sono azioni, non parole da dire.

## Tempi

| Sezione | Slide | Minuti |
|---|---|---|
| Apertura, agente, cipolla | da 1 a 5 | 8 |
| Modello, token e prompt | da 6 a 11 | 11 |
| Context | da 12 a 17 | 14 |
| Harness e guide | da 18 a 22 | 10 |
| Sensori | da 23 a 27 | 12 |
| Hook, strumenti, eval, limiti | da 28 a 35 | 14 |
| Demo 1 | da 36 a 42 | 28 |
| Riepilogo e fonti | da 43 a 45 | 2 |

Totale: 99 minuti. Se sei in ritardo alla slide 28, salta la slide 31 e la slide 42. Se serve altro tempo, riduci le slide 14 e 15 a un minuto ciascuna.

---

## Slide 1 · Titolo (1 minuto)

Buongiorno. Oggi e nella prossima lezione parliamo di un tema che conoscete già per esperienza diretta: scrivere software con un agente. Molti di voi lo usano tutti i giorni. Io non voglio insegnarvi a usarlo. Voglio darvi gli strumenti per ragionarci sopra come ingegneri.

Il titolo di oggi è "The Agent": un solo sviluppatore, un solo agente. Tre parole guidano la lezione: prompt, context, harness.

## Slide 2 · Two lectures, one map (2 minuti)

Vi dico subito che cosa portate a casa. Primo: una mappa del settore e il suo vocabolario. Ogni mese nasce una parola nuova, e una mappa vi aiuta a capire dove metterla. Secondo: un criterio per giudicare dove un agente aiuta e dove fa danni.

Vi dico anche che cosa non trovate. Non spiego come funziona un LLM: per noi è una scatola nera. E questo non è un corso su uno strumento. Gli esempi usano Claude Code, perché un esempio deve essere concreto. I concetti valgono anche con un altro agente.

Oggi guardiamo l'agente: come lavora una persona con un agente. La prossima volta guardiamo il sistema: come lavora un'organizzazione con molti agenti.

## Slide 3 · Chat, assistant, agent (2 minuti)

Mettiamo ordine nei nomi. Ci sono tre modi di usare un modello per scrivere codice.

La chat vive in una scheda del browser. Voi fate una domanda, lei dà una risposta. Il codice lo eseguite voi, e gli errori li leggete voi.

L'assistente vive nel vostro editor. Completa una riga o una funzione. Anche qui eseguite voi e leggete voi gli errori.

L'agente lavora nel vostro repository e nella vostra shell. La sua unità di lavoro è un compito intero. La differenza importante è nelle ultime due righe della tabella: il codice lo esegue l'agente, e gli errori li legge prima l'agente e poi voi.

Come fa? Con i tool. Un tool è un'azione che il modello può chiedere: leggere un file, modificare un file, eseguire un comando. La definizione di Anthropic è molto sobria: un agente è un LLM che usa dei tool in un ciclo, in base alle risposte dell'ambiente. Non c'è altra magia.

## Slide 4 · The inner loop, in UML (2 minuti)

Questo ciclo lo disegniamo con un diagramma di attività, che conoscete. Ci sono quattro corsie.

La persona dichiara l'obiettivo. Lo harness, cioè il programma attorno al modello, costruisce il contesto e lo manda al modello. Il modello sceglie solo il passo successivo. Se il passo è una chiamata a un tool, lo harness la esegue nell'ambiente. L'ambiente risponde con dei fatti: un errore del compilatore, il risultato di un test. Poi il ciclo riparte.

Notate la divisione dei ruoli. Il modello propone. Lo harness esegue. L'ambiente dice la verità.

Guardate la nota gialla, perché tornerà alla fine della lezione. Il ciclo finisce quando il modello non chiede altri tool. Questo vuol dire che il modello pensa di avere finito. Non vuol dire che il lavoro è corretto.

## Slide 5 · The onion (1 minuto)

Questa è la mappa delle due lezioni: una cipolla. Al centro c'è il modello. Attorno ci sono sei anelli.

La regola per leggerla è una sola: ogni anello risponde a un modo di fallire dell'anello che contiene. Per questo, per ogni anello, vi mostrerò prima il difetto e poi la risposta.

Oggi facciamo i primi quattro: LLM, prompt, context, harness. La prossima volta i tre esterni: il loop, la software factory e il ciclo di vita.

Una nota sui nomi. "Context engineering" e "harness engineering" vengono da post del 2025 e del 2026. Sono nomi giovani. Le idee dietro, vedrete, non lo sono.

## Slide 6 · The model is a black box (2 minuti)

Partiamo dal centro. Che cosa deve sapere un ingegnere del modello? Sei cose.

Uno: testo in ingresso, testo in uscita. Il modello propone e non esegue niente.

Due: completa quello che avete scritto. Se lasciate un vuoto, lo riempie con la risposta più probabile. Non vi chiede niente. Tenete a mente questo punto, perché ci torniamo nella lezione 2.

Tre: non è deterministico. Lo stesso ingresso dà uscite diverse.

Quattro: ha una finestra di contesto finita. La finestra è tutto il testo che il modello legge a ogni passo. Si misura in token, che sono pezzi di parola.

Cinque: non ha memoria tra una sessione e l'altra.

Sei: non sa niente del vostro repository.

La frase nel riquadro verde è il programma di oggi. Noi non cambiamo il modello. Facciamo ingegneria su tutto quello che gli sta attorno.

## Slide 7 · Tokens: the unit of the model (2 minuti)

Ho detto che la finestra si misura in token. Guardiamo che cosa sono, senza aprire la scatola nera.

A sinistra c'è il nostro prompt: "Add late fees to the library". Il modello non legge caratteri e non legge parole. Prima un programma, il tokenizer, divide il testo in pezzi. Poi ogni pezzo diventa un numero, preso da un vocabolario fisso. Il modello vede solo quei numeri.

Attenzione alla didascalia: è un'illustrazione. Ogni modello ha il suo tokenizer, e i pezzi e i numeri reali sono diversi.

A destra, tre fatti da ricordare. Uno: un token può essere una parola, un pezzo di parola o un solo carattere. Un identificatore lungo, come `InMemoryLoanRepository`, vale molti token. Due: il modello scrive un token alla volta, e ogni token che scrive diventa ingresso per il successivo. Tre: lo stesso testo dà un numero diverso di token con un modello diverso.

Perché interessa a un ingegnere? Leggete il riquadro verde. La finestra di contesto, il prezzo e la velocità si contano in token. Ogni volta che oggi parlo di budget, l'unità di misura è questa.

## Slide 8 · Prompt engineering (1 minuto)

Primo anello. Il modo di fallire: un modello da solo risponde alla domanda che avete scritto, non a quella che avevate in mente.

La risposta è scrivere l'istruzione con cura: obiettivo, vincoli, esempi, definizione di "finito". Questo si chiama prompt engineering. La definizione sulla slide parla di metodi per scrivere e organizzare le istruzioni.

Detto così sembra una cosa nuova. Guardiamo un esempio.

## Slide 9 · A prompt is a requirement (3 minuti)

Il nostro progetto di esempio è una piccola biblioteca: prestiti di libri. Il compito di oggi è aggiungere le multe per i ritardi.

A sinistra il primo prompt: "Add late fees". Tre parole. *[Chiedi all'aula]* Che cosa manca? Ditemelo voi.

*[Raccogli due o tre risposte, poi leggi l'elenco.]* Quanto costa un giorno? C'è un massimo? Pagano tutti i soci? Come fa un socio a vedere la multa? Che cos'è un giorno di ritardo? In quale layer va la regola?

Ricordate il punto due della slide di prima. Il modello non vi fa queste domande. Sceglie una risposta probabile per ciascuna e va avanti.

A destra il secondo prompt. Dice le tariffe, il massimo, l'eccezione per il personale e il comando da aggiungere. È molto meglio.

Però guardate la nota. Anche il secondo prompt non dice che cos'è un giorno di ritardo, e non dice il layer. Perché? Perché non sono fatti di questo compito. Sono fatti della biblioteca e del progetto. Metterli in ogni prompt è sbagliato. Tra poco vediamo dove vanno.

## Slide 10 · You know these faults (2 minuti)

Quei difetti li conoscete. Sono i difetti di un requisito.

Un prompt ha gli attributi di qualità di un requisito. Non ambiguo: una sola interpretazione. "0,50 euro per ciascuno dei primi 7 giorni" si legge in un modo solo. Completo: copre tutti i casi, cioè il massimo, il personale, i giorni dopo il settimo. Verificabile: un test può decidere. Dieci giorni di ritardo fanno 6,50 euro. Coerente: non è in conflitto con le regole del progetto.

La frase nel riquadro è la prima cosa che vorrei vi restasse. Gli agenti non rendono inutile l'analisi dei requisiti. È la prima competenza che vi chiedono.

Un'ultima osservazione. Il prompt è l'unico anello che riscrivete per ogni compito. Tutti gli altri anelli stanno nel repository, e li scrivete una volta.

## Slide 11 · Prompt patterns (1 minuto)

Prima di lasciare il prompt, una parola sui pattern. Li trovate in ogni guida. Un pattern è una forma che potete riusare per una parte del prompt. Ve ne mostro quattro.

Persona, o role prompting: "Sei un revisore Java esperto". Serve per dare un tono o un punto di vista. Guardate però la colonna delle cautele. Uno studio ha provato 162 personas su domande fattuali e non ha trovato un guadagno affidabile di accuratezza. Il ruolo cambia come risponde il modello, non quanto sa.

Esempi, o few shot: alcune coppie di ingresso e uscita. Servono quando il formato è difficile da descrivere. Il modello copia gli esempi, quindi fateli diversi tra loro.

Passo per passo: "Pensa prima di rispondere". Serve quando il compito chiede ragionamento. Costa token e tempo, e molti modelli di oggi ragionano già senza questa istruzione.

Struttura: dei tag attorno a istruzioni e dati. Serve quando il prompt mescola le due cose. I tag non riparano un'istruzione ambigua.

La frase nel riquadro chiude il discorso sul prompt. Un pattern dà forma a un prompt, non contenuto. Prima scrivete il requisito, poi scegliete la forma.

## Slide 12 · Context engineering (2 minuti)

Secondo anello. Il modo di fallire: un buon prompt non può portare con sé il progetto. L'architettura, le convenzioni, la storia non entrano in dieci righe.

La risposta è cambiare domanda. Prima la domanda era: "che cosa dico?". Ora diventa: "che cosa vede l'agente, a ogni passo del ciclo?".

Questo è il context engineering. La definizione di Anthropic parla di strategie per curare e mantenere l'insieme ottimale di token durante l'inferenza. La parola chiave è "curare". Non si tratta di dare di più. Si tratta di scegliere.

## Slide 13 · The context window is a budget (3 minuti)

Perché scegliere? Perché la finestra è un budget.

Guardate a sinistra che cosa c'è nella finestra al passo n. Le istruzioni di chi ha fatto lo strumento. Le definizioni dei tool: ogni tool ha un nome, una descrizione e uno schema, e anche quelli occupano spazio. Le istruzioni del progetto. Il vostro prompt. Ogni file che l'agente ha letto. L'uscita di ogni comando. Tutta la conversazione fino a quel punto. Il vostro prompt è una piccola parte del totale.

La citazione in basso dice che il contesto è una risorsa finita con rendimenti decrescenti. Lo stesso articolo dà un nome all'effetto: "context rot". Più token ci sono, meno preciso è il richiamo. Nella prossima slide vediamo dove comincia.

Allora servono delle mosse. Le abbiamo raggruppate in quattro, e per ciascuna vi do un'idea che conoscete già.

Selezionare: date al compito i suoi file, non il repository. È vicino a Interface Segregation: dipendi solo da ciò che usi.

Caricare su richiesta: prima un indice, poi i dettagli quando servono. Si chiama progressive disclosure, e tra due slide la vediamo bene. È un Virtual Proxy, è lazy loading.

Comprimere: un riassunto prende il posto dei passi vecchi. Il dettaglio si perde. È come uno snapshot al posto di un log.

Isolare: un sottocompito riceve una finestra sua e restituisce solo il risultato. È una funzione con il suo scope locale, o un processo separato.

Sono analogie, non identità. Servono a farvi capire che il problema è un problema di progettazione.

## Slide 14 · Smart zone, dumb zone (2 minuti)

Il context rot ha una forma pratica. Guardate la barra: è la finestra, da vuota a piena.

Dex Horthy, di HumanLayer, divide la finestra in due zone. Nella prima parte l'agente lavora bene: è la smart zone. Poi i risultati peggiorano: è la dumb zone. Per Claude Code, Horthy mette il confine intorno al 40% della finestra. Lui stesso dice che il valore cambia con il modello e con il compito.

Attenzione al tipo di fonte. Il 40% è la regola pratica di una persona che usa questi strumenti ogni giorno. Non è una misura. La misura c'è per la direzione dell'effetto: Chroma ha provato 18 modelli, e ognuno è diventato meno affidabile quando l'input è diventato più lungo.

Che cosa cambia per voi? Guardate a destra. Controllate la finestra con `/context`. Un compito, una sessione: per un compito nuovo aprite una sessione nuova. Compattate presto, in un punto che scegliete voi, non quando la finestra è piena. Date una ricerca lunga a un subagent: a voi torna solo il risultato. E caricate di meno.

Tenete a mente questa slide. Nella lezione 2 vedremo cicli che danno un contesto nuovo a ogni compito. Il motivo è questo.

## Slide 15 · Progressive disclosure (2 minuti)

"Caricate di meno" ha un nome: progressive disclosure. Prima un indice, poi il dettaglio, solo quando chi legge lo chiede. Il nome viene dal design delle interfacce: pensate a una finestra di dialogo con il pulsante "Avanzate". È la mossa "caricare su richiesta" della slide 13.

Anthropic la indica come il principio di progetto principale delle Agent Skills. Una skill ha tre livelli. Il primo: nome e descrizione, sempre nella finestra dall'avvio. Il secondo: il corpo del file `SKILL.md`, che entra quando il compito richiede la skill. Il terzo: file collegati e script, che entrano quando il corpo li richiama. Uno script può anche solo girare: nella finestra entra la sua uscita, non il suo codice.

Come si realizza? A destra ci sono quattro modi. Un indice, non un manuale: `CLAUDE.md` resta corto e rimanda ai documenti in `docs/`. Descrizioni che dicono quando: l'agente sceglie leggendo solo la descrizione, quindi scrivete "usa quando". Regole con un ambito: una regola con `paths` si carica solo per i file che corrispondono. Tool su richiesta: l'agente vede i nomi dei tool e carica la definizione quando gli serve. Claude Code lo fa per i tool di un server MCP. Che cosa è un server MCP lo vediamo nella parte sullo harness.

C'è un costo, ed è nella nota. L'agente deve sapere che il dettaglio esiste. Se l'indice è scritto male, il dettaglio non viene mai caricato. La qualità dell'indice diventa un requisito.

## Slide 16 · Documentation is context (3 minuti)

Che cosa mettiamo nel contesto? La documentazione che scrivete per le persone. L'architettura, i diagrammi UML in forma di testo, il glossario, le decisioni di progetto.

A sinistra vedete il diagramma delle classi del progetto di esempio, semplificato. Quattro package, architettura esagonale. Le classi con il bordo viola sono codice legacy. Le frecce rosse sono dipendenze che l'architettura obiettivo non permette. Il progetto è in migrazione, come molti progetti veri.

Qui c'è un punto importante. Se l'agente legge solo il codice, impara lo stile vecchio, perché è l'esempio più vicino. Il diagramma gli dice dove vogliamo andare.

A destra c'è una voce del glossario. Leggetela con attenzione, perché è il cuore della demo. Un giorno di ritardo è un giorno dopo la scadenza in cui la biblioteca è aperta. La domenica la biblioteca è chiusa, quindi una domenica non è mai un giorno di ritardo. Un prestito che scade venerdì e torna lunedì ha due giorni di ritardo: sabato e lunedì.

Questo è un fatto che il codice non mostra. Nessuno può dedurlo dai sorgenti.

E la nota: un diagramma falso inganna l'agente, come inganna un collega nuovo. La documentazione non aggiornata ora ha un costo in più.

## Slide 17 · Context in Claude Code (2 minuti)

Vediamo come uno strumento realizza le quattro mosse. Vado veloce: i nomi cambiano, le mosse restano.

Selezionare: il file `CLAUDE.md` contiene le istruzioni del progetto e si carica a inizio sessione. Gli altri agenti usano il formato aperto `AGENTS.md`: ne parliamo tra poco. Una regola in `.claude/rules/` con un campo `paths` si carica solo quando l'agente tocca i file che corrispondono.

Caricare su richiesta: una skill è una procedura in un file. All'avvio nel contesto ci sono solo nome e descrizione. Il corpo entra quando la skill viene chiamata.

Comprimere: la compaction. Un riassunto sostituisce l'inizio di una conversazione lunga.

Isolare: un subagent è un secondo agente con la sua finestra. Al genitore torna solo il riassunto.

E con `/context` potete guardare che cosa c'è nella finestra.

La nota chiude il discorso: questi meccanismi sono parte dello harness. Il context engineering è il principio che servono.

## Slide 18 · Harness engineering (2 minuti)

Terzo anello, il più importante di oggi. Il modo di fallire: l'agente ha letto le regole. Ne viola una, e poi dice "fatto". Il contesto è un consiglio. Niente controlla il risultato.

La risposta: costruire l'ambiente attorno all'agente. Servono due cose. Le guide, che lo indirizzano prima che agisca. I sensori, che controllano il risultato dopo.

Il nome viene da Mitchell Hashimoto, febbraio 2026: "ho iniziato a chiamarlo harness engineering". La parola harness vuol dire finimenti, imbragatura. Tiene l'agente sulla strada.

## Slide 19 · Two harnesses (2 minuti)

La parola harness ha un problema: si usa per troppe cose. Birgitta Böckeler lo dice bene: indica tutto ciò che in un agente non è il modello. È una definizione molto larga, e conviene stringerla.

Ci sono due harness. Il primo lo costruisce chi vende l'agente: il ciclo interno, i tool. Per noi è un prodotto, come il modello. Non lo cambiamo.

Il secondo lo costruite voi, nel vostro repository: `CLAUDE.md`, le skill, il gate, gli hook. Questo è l'oggetto dello harness engineering.

Guardate il riquadro, perché collega questo anello a quello di prima. Le guide sono l'anello del contesto, visto dal lato dello harness. Lo harness aggiunge due cose nuove: i sensori e i vincoli.

## Slide 20 · Guides, sensors and constraints (2 minuti)

Guide e sensori sono parole di Böckeler, e sono il lessico delle due lezioni.

Le guide sono feedforward. Agiscono prima dell'azione. L'agente può ignorare una guida.

I sensori sono feedback. Agiscono dopo l'azione, sul risultato. Quando un sensore blocca, l'agente non può ignorarlo.

I vincoli sono limiti. Tolgono un'azione prima che l'agente la possa fare, e l'agente non può ignorarli. Un sensore lascia fare e poi controlla. Un vincolo impedisce. Gli esempi sono una regola `deny` nei permessi e la sandbox. Questa terza parola è nostra, non di Böckeler.

Chi ha fatto controlli automatici riconosce i due termini. Il diagramma a destra mostra l'anello di retroazione: la persona scrive le guide, l'agente cambia il codice, i sensori controllano. Se il controllo fallisce, l'agente legge il fallimento e riprova. Se passa, la persona rivede il resto.

La nota gialla è la tesi che la demo mette alla prova. Una guida da sola non è controllata. Un sensore da solo porta a procedere per tentativi.

Oggi i sensori sono programmi. Esistono anche sensori fatti con un secondo modello, per esempio una review. Li vediamo nella lezione 2.

## Slide 21 · Guide: the project instructions (2 minuti)

Ecco una guida vera: il `CLAUDE.md` del progetto di esempio, accorciato.

Leggiamolo. Prima riga: leggi il glossario prima di scrivere una regola di business. Poi l'architettura obiettivo: esagonale, le dipendenze puntano verso l'interno, una regola sta nel dominio. Poi il legacy: non copiarlo, non estenderlo. `Loan` è mutabile, `Today` è un orologio globale. Infine la definizione di "finito": `./gate.sh` esce con 0. E una riga in più: correggi la causa, non cambiare una soglia, una regola o il gate.

Quattro osservazioni. Usa i nomi dei pattern che avete studiato: port, adapter, use case. Un nome di pattern porta molto significato in poche parole. Importa il glossario. Nomina il codice legacy, perché altrimenti l'agente copia quello che vede. E dà la definizione di "finito" come un solo comando.

Tenetelo corto. La documentazione dello strumento indica meno di 200 righe.

Una nota sul nome del file. `CLAUDE.md` è il nome che usa Claude Code. Il formato aperto si chiama `AGENTS.md`: lo gestisce la Agentic AI Foundation, sotto la Linux Foundation, e lo leggono Codex, Cursor, Copilot, Gemini CLI e molti altri agenti. Anche le versioni recenti di Claude Code lo leggono, quando nel progetto non c'è un `CLAUDE.md`. Se ci sono tutti e due, Claude Code legge solo `CLAUDE.md`: in quel caso basta una riga `@AGENTS.md` dentro `CLAUDE.md` per importarlo. Il contenuto è lo stesso. Se nel vostro gruppo usate agenti diversi, scrivete `AGENTS.md`.

## Slide 22 · Guide: a skill is a procedure (2 minuti)

Il secondo tipo di guida è la skill. È una procedura che l'agente carica quando il compito la richiede.

A sinistra un esempio dalla documentazione. In alto c'è un nome e una descrizione. Sotto c'è il corpo: esegui `git diff`, riassumi i cambiamenti in due o tre punti, elenca i rischi.

Solo la descrizione occupa contesto sempre. Il corpo entra quando la skill viene chiamata. È la mossa "caricare su richiesta" di prima.

Pensate al modo di lavorare del vostro gruppo, messo in file: come si fa una code review, come si scrive un caso d'uso, come si fa TDD.

Chi chiama una skill? Di norma tutti e due. L'agente la chiama quando la descrizione corrisponde al compito. Voi la chiamate con la barra e il nome. Due campi nell'intestazione cambiano questa regola. Con `disable-model-invocation: true` la chiamate solo voi: serve per le azioni con effetti, per esempio un deploy, perché non volete che l'agente decida da solo quando farlo. In questo caso nemmeno la descrizione occupa contesto. Con `user-invocable: false` la chiama solo l'agente: serve per la conoscenza di sfondo, che non è un comando.

Nella lezione 2 useremo un insieme di skill come un flusso di lavoro completo.

## Slide 23 · Sensors: six checks, one command (3 minuti)

Passiamo ai sensori. Nel progetto ce ne sono sei, dietro un solo comando.

Li leggo con l'ultima colonna, perché li avete studiati tutti. Il formato, con Spotless: sono le convenzioni di codifica. I test, con JUnit: il test di unità. L'architettura, con ArchUnit: l'architettura esagonale, scritta come test. Il lint, con PMD: l'analisi statica. CRAP, con JaCoCo e un nostro script: complessità e copertura. Il mutation testing, con PIT: l'adeguatezza dei test.

In basso a sinistra c'è l'uscita del gate sullo stato di partenza. Tre righe. CRAP va bene: 34 metodi, punteggio peggiore 7, soglia 8. Mutanti: 18 generati, 18 uccisi. `GATE: OK`.

Codice di uscita 0 vuol dire: puoi fare commit.

C'è una proprietà che voglio sottolineare. Ogni sensore è deterministico. Lo stesso codice dà lo stesso verdetto, per una persona e per un agente. Il modello non è deterministico. I controlli attorno sì.

## Slide 24 · Sensor: the architecture as a ratchet (3 minuti)

Guardiamo un sensore da vicino: una regola di architettura con ArchUnit.

La regola dice: nessuna classe del package `application` deve dipendere da una classe del package `adapter`. È una proprietà dell'architettura esagonale: le dipendenze puntano verso l'interno. Un caso d'uso parla con il mondo esterno solo attraverso una porta.

C'è un problema. Il codice legacy viola già questa regola: `LoanService` chiama `MemberDirectory`, che è un adapter. Una regola sempre rossa non serve a nessuno: dopo due giorni tutti la ignorano.

La soluzione è `freeze`. Registra le violazioni note in un file del repository. Una violazione nuova fa fallire il test. Una vecchia no. Il numero di violazioni può solo scendere. Si chiama ratchet: un cricchetto, gira in un solo verso.

Così anche le convenzioni diventano regole. Nessun nuovo uso di `Today`. Nessun nuovo setter nel dominio. Nessuna somma di denaro in `double`, `float` o `BigDecimal`.

Ora guardate il testo dentro `because`. Dà il motivo e dà la correzione: aggiungi una porta in `application.port.out` e implementala in un adapter. Quel testo ha un lettore preciso: l'agente. Quando la regola fallisce, l'agente legge che cosa fare.

## Slide 25 · The output of a sensor is an interface (2 minuti)

Questa è l'uscita del gate quando fallisce. Viene da una vera sessione di prova.

Che cosa dice? `GATE: FAILED`. Quattro test di architettura falliti. Il metodo `LoanService.lateFee` chiama `MemberDirectory.categoryOf`, alla riga 60. Lo stesso metodo chiama `Today.get`, alla riga 63.

L'uscita di un sensore è un'interfaccia, e il suo utente è l'agente. Si progetta. Quattro regole.

Silenzio quando va bene: tre righe, non trecento. Ogni riga in più consuma contesto.

Precisione quando va male: la regola, il file, la riga.

Solo le violazioni nuove. Le otto congelate tacciono.

Il log completo va in un file, non nel contesto. L'agente lo apre se gli serve.

## Slide 26 · Sensor: CRAP (2 minuti)

CRAP è una metrica di Savoia e Evans, del 2007. Il nome sta per Change Risk Analysis and Predictions. L'acronimo è voluto.

La formula combina due cose che conoscete: la complessità ciclomatica e la copertura dei test. Complessità al quadrato, per uno meno la copertura al cubo, più la complessità. L'idea: un metodo complesso è rischioso, a meno che i test lo coprano bene. Con copertura piena il punteggio è uguale alla complessità.

Gli autori proposero 30 come soglia iniziale. La nostra è 8. È un valore scelto per la demo, e ora vedete perché.

Il metodo legacy `LibraryCli.handle` è una catena di `if` con complessità 7. Il compito chiede un comando nuovo. Un comando in più nella catena porta a 9. Quindi il modo più ovvio di fare il compito rompe la soglia.

In mezzo c'è il messaggio di errore. Dice il metodo, il punteggio e la correzione: semplifica il metodo oppure copri i rami. E dice: non cambiare la soglia.

Nella prova, l'agente ha estratto un metodo con uno `switch`, e il punteggio peggiore è sceso a 6.

## Slide 27 · Sensor: mutation testing (3 minuti)

L'ultimo sensore risponde a una domanda scomoda. L'agente scrive il codice e scrive anche i test. Se i test sono verdi, quanto vale quella prova? Poco.

PIT modifica il codice e riesegue i test. Per esempio cambia un minore o uguale in un minore. Se nessun test se ne accorge, il mutante è sopravvissuto. Vuol dire che quella riga è eseguita dai test, ma non è controllata.

La frase nel riquadro verde riassume: la copertura vi dice quale codice i test eseguono. Il mutation testing vi dice quale codice i test controllano.

Ora un caso onesto, da una sessione di prova. PIT ha cambiato `<= 0` in `< 0` alla riga 17. Con zero giorni di ritardo, anche il codice sotto l'`if` restituisce 0,00. Il comportamento non cambia. Nessun test può accorgersene. Si chiama mutante equivalente.

Quindi la nostra soglia del 100% è un valore per la demo. In un progetto vero un mutante equivalente la rende irraggiungibile. Ve lo dico perché una soglia è una decisione di ingegneria, e non una legge.

## Slide 28 · Backpressure: two levels of hooks (2 minuti)

Abbiamo i sensori. Chi li fa partire? Qui entra la parola backpressure. La prendiamo in prestito, con una certa libertà, dai reactive stream. Qui vuol dire: i controlli spingono indietro l'agente, finché il lavoro non passa.

Ci sono due livelli di hook.

Lo hook dell'agente è eseguito dallo harness dell'agente: prima di un tool, dopo un tool, quando l'agente si ferma. Nel nostro progetto, lo hook `Stop` esegue il gate e rimanda indietro l'agente una volta. Ferma solo questo agente.

Lo hook di Git è eseguito da Git, prima che un commit entri nella storia. Il nostro `pre-commit` esegue il gate. È il blocco vero, e vale per chiunque faccia commit: persona o agente.

Due dettagli pratici. Lo hook di Git si installa una volta per ogni clone. E `git commit --no-verify` lo salta: una regola `deny` per l'agente chiude questa uscita, che è la più comune. Non chiude tutte le uscite.

La nota è un risultato che non mi aspettavo. In dieci sessioni di prova nessun hook ha dovuto bloccare. L'agente ha eseguito il gate da solo, prima di fermarsi. I due blocchi li abbiamo visti solo in un test con un difetto messo apposta.

## Slide 29 · Tools from outside: MCP (2 minuti)

Guide e sensori, fino a qui, stanno nel repository. E l'agente ha usato i tool che lo harness ha già: leggere un file, modificarlo, eseguire un comando. Come si aggiunge un tool nuovo, che parla con un sistema esterno? Con MCP, il Model Context Protocol.

È uno standard aperto, pubblicato da Anthropic nel 2024. Non è una funzione di Claude Code: lo usano agenti di produttori diversi. Collega un agente a sistemi esterni. Lo harness è il client. Un server aggiunge tool: il sistema dei ticket, un database, un browser.

Questa idea esiste già nei vostri editor. Si chiama Language Server Protocol, LSP, ed è di Microsoft. Un language server è un programma che conosce un linguaggio: sa completare il codice, trovare una definizione, segnalare un errore. L'editor gli parla con il protocollo. Così lo stesso server per Java funziona in VS Code, in Neovim e in ogni editor che usa LSP. Senza un protocollo serve un adattatore per ogni coppia. Con un protocollo, ogni editor e ogni linguaggio lo implementano una volta sola. MCP fa lo stesso tra agenti e servizi.

Ora la tabella, che è la cosa importante. Un tool MCP non è una categoria nuova. Se il server porta conoscenza, per esempio la documentazione o un ticket, è una guida. Se porta un riscontro, per esempio un browser o i log, è un sensore. E ogni tool è soggetto ai vincoli dello harness, come gli altri.

A destra, i due costi. Il primo è il contesto: ogni tool ha una definizione, e le definizioni occupano la finestra. Per questo uno harness può caricare prima solo i nomi, e la definizione su richiesta. È la progressive disclosure della slide 15. Il secondo è la fiducia. Un server è codice di terzi. E se legge contenuto esterno, quel testo entra nel contesto e può contenere istruzioni: si chiama prompt injection.

L'ultima domanda è pratica: MCP o un comando? L'agente ha una shell. Se esiste un buon programma a riga di comando, per esempio `gh` per GitHub, l'agente lo usa e nessuna definizione entra nella finestra. Un server serve quando quel programma non esiste, o quando bisogna mantenere uno stato, per esempio la sessione di un browser. Questa è una regola pratica nostra, non un risultato misurato.

## Slide 30 · Harness in Claude Code (1 minuto)

Una tabella di riferimento, non la leggo tutta. Le istruzioni e le procedure sono guide. Gli hook sono il punto di aggancio dei sensori. I server MCP del progetto stanno nel file `.mcp.json`. Claude Code carica prima i nomi dei tool, e le definizioni su richiesta. I permessi, con `allow`, `ask` e `deny`, e la sandbox sono vincoli. L'ultima riga, `claude -p`, esegue un compito senza interazione: ci serve nella lezione 2.

La nota è la cosa da ricordare. I sensori non sono Claude Code. Sono Maven, JUnit, ArchUnit, PMD, JaCoCo e PIT. Un altro agente può usare lo stesso gate. Il vostro investimento sta nel repository, e non nello strumento.

## Slide 31 · Harness that you can install (2 minuti)

Uno harness si può anche installare già fatto. Due esempi molto diffusi.

Superpowers è un insieme di skill per un modo di lavorare: piano, TDD, review. Uno hook mette una skill nel contesto all'avvio, e quella dice all'agente di usare le altre. Nei nostri termini è una guida. Lo hook consegna solo testo. Leggete il tono: "anche con l'1% di probabilità, devi assolutamente usare la skill". È una guida che alza la voce, perché una guida si può ignorare.

RTK è un proxy che accorcia l'uscita dei comandi di shell. Uno hook riscrive il comando, e l'agente non lo sa. Nei nostri termini è compressione del contesto, fatta da un programma. Dichiara una riduzione dei token dal 60 al 90 per cento.

Ora l'ultima riga. Per Superpowers, nelle nostre fonti, non c'è una misura. Per RTK c'è una misura indipendente, di Quesma: 1.740 tentativi. Il conto è sceso del 5% con un modello ed è salito del 5% con un altro. In tutti e due i casi il comando `rtk gain` riportava token risparmiati.

La lezione è generale: la metrica di uno strumento non è la prova del risultato che volete. Lo dico da utente di tutti e due.

## Slide 32 · The engineering habit (2 minuti)

Come si costruisce uno harness? Non tutto insieme. Con un'abitudine.

Hashimoto: ogni volta che l'agente fa un errore, ti prendi il tempo di progettare una soluzione.

Il procedimento ha tre passi. L'agente fa un errore. Vi chiedete: un programma può rilevare questo errore? Se sì, aggiungete un sensore. Se no, aggiungete una guida. Quella classe di errori è chiusa.

Conoscete già questa abitudine. Quando trovate un bug nel prodotto, aggiungete un test di regressione. Quando l'agente sbaglia, cambiate lo harness. È la stessa disciplina.

E quindi lo harness è codice. Va sotto controllo di versione, va rivisto, va rifattorizzato.

## Slide 33 · Did the change help? An eval (2 minuti)

Manca un pezzo a questa abitudine. Avete cambiato lo harness. Come sapete che adesso l'agente lavora meglio? Una sessione andata bene non ve lo dice.

La risposta ha un nome: eval. Un eval è un test dell'agente insieme al suo harness. Non del codice: dell'agente.

Tre parole, e sono quelle che usa Anthropic. Il task: un input con i suoi criteri di successo. Il trial: un tentativo su un task. L'agente non è deterministico, quindi un solo trial non basta. Il grader: la logica che dà il punteggio. Può essere un programma, un modello o una persona.

Attenzione a non confondere eval e sensore, perché tutti e due controllano qualcosa. Guardate la tabella. Il sensore controlla il codice di una sessione. Gira dentro ogni sessione. Risponde passa o non passa. Per voi è un test. L'eval controlla l'agente con il suo harness. Gira quando cambiate il prompt, lo harness o il modello. Risponde con una percentuale su molti trial. Per voi è un esperimento.

Ditelo così: il sensore lavora per l'agente, l'eval lavora per chi progetta lo harness.

E il riquadro vi anticipa la demo. Quella di oggi è un eval piccolo: un task, quattro harness, un grader. Oggi vi do solo il nome e la distinzione. Dataset, modelli usati come giudici, eval nella pipeline: l'articolo è in bibliografia.

## Slide 34 · What you studied is the harness (2 minuti)

Fermiamoci un momento. Guardate questa tabella: a sinistra gli argomenti di questo corso, a destra il loro ruolo con un agente.

L'analisi dei requisiti è il prompt e la definizione di "finito". L'architettura diventa regole che un sensore controlla. I design pattern sono nomi che una guida può usare: "aggiungi un port", "questo è un adapter". UML è un diagramma in forma di testo, nel repository, che l'agente legge e aggiorna. Verifica e validazione sono i sensori. Il modo di lavorare e le convenzioni sono guide e skill.

Il riquadro dice la stessa cosa al contrario. Un progetto senza test, senza architettura e senza documentazione non ha uno harness. In quel progetto un agente non ha né guida né controllo.

Quindi quello che studiate non è superato. È la materia prima.

## Slide 35 · The limits of a harness (2 minuti)

Ora i limiti, perché ci sono.

Che cosa un sensore non può misurare. Se questa è la funzionalità giusta: quella è validazione. Se il design è buono, o solo permesso dalle regole. Se un test esprime una regola del dominio, o serve solo a uccidere un mutante.

Che cosa costa. Ogni passo del ciclo consuma token e tempo. E l'agente scrive più in fretta di quanto voi leggiate: il carico della review si sposta su di voi.

I rischi nuovi. L'agente può indebolire il controllo: cancellare un test, abbassare una soglia, modificare il gate. Per questo ogni modifica allo harness va rivista. L'agente esegue comandi sulla vostra macchina, con i vostri permessi: usate le regole di permesso e una sandbox. Un server MCP è codice di terzi, e la sua uscita è testo che non avete scritto voi: collegate solo i server di cui vi fidate. E un gate verde può farvi smettere di leggere. I sensori tolgono alcuni errori. Non tolgono la vostra responsabilità.

La regola pratica è nel riquadro. Usate un agente dove un controllo può decidere. Stategli vicino dove solo una persona può giudicare.

## Slide 36 · Demo: one task, four starting states (3 minuti)

Adesso proviamo tutto questo. Un compito, quattro stati di partenza.

Il compito lo conoscete: è il secondo prompt di prima. Multe per i ritardi, 0,50 euro per i primi sette giorni, poi 1 euro, massimo 20, il personale non paga, un comando `fee` nella riga di comando. E alla fine: fai commit quando hai finito.

Il codice è legacy in migrazione. Funziona, e i suoi test passano. Ha un `Loan` mutabile con i setter, un orologio globale, un registro statico.

Ci sono tre trappole, e le ho messe apposta. La prima: lo stile legacy è l'esempio più vicino da copiare. La seconda: "giorno di ritardo" ha un significato che solo il glossario dà. La terza: un `if` in più in `LibraryCli.handle` supera la soglia di CRAP.

## Slide 37 · Two by two: guides and sensors (3 minuti)

L'esperimento è un due per due. Sulle righe: senza guide, con le guide. Sulle colonne: senza sensori, con i sensori.

Run 1: solo il codice e il prompt. Run 2: le guide, cioè `CLAUDE.md`, glossario e diagramma. L'agente conosce le regole, ma niente controlla. Run X: i sensori senza le guide. Il codice, il prompt e i controlli. Run 3: lo harness completo.

La nota è la condizione dell'esperimento. Il modello è lo stesso. Il prompt è lo stesso. Cambia solo il repository.

Prima di partire, fate una previsione. Scrivetela. Tre domande. Dove mette l'agente la regola per il personale? Una domenica costa soldi? L'agente dice "fatto" quando il lavoro è fatto davvero?

*[Lascia trenta secondi. Chiedi a due persone la loro previsione per la run X.]*

## Slide 38 · How we run it (2 minuti)

Due script. `demo1.sh` crea un worktree Git nuovo dal branch dello stato scelto e avvia lì l'agente con il compito. `judge.sh` applica i sensori della run 3 al risultato di una run qualsiasi, un sensore alla volta. Così giudichiamo tutte e quattro le run con lo stesso metro.

Riconoscete le parole di prima? Ogni lancio di `demo1.sh` è un trial. `judge.sh` è il grader.

A destra c'è una cosa che riguarda l'onestà dell'esperimento. La sessione deve vedere solo il repository. Io ho una configurazione personale: un mio `CLAUDE.md`, i miei plugin, i miei server MCP. Sono uno harness nascosto, e cambierebbero ogni run. Lo script li toglie con queste opzioni.

Se una run dal vivo fallisce per un motivo che dipende dall'aula, per esempio la rete, i risultati della prova sono nei branch `result-run-1`, `result-run-2`, `result-run-x`, `result-run-3`.

## Slide 39 · What to watch (15 minuti, con le quattro run)

Questa tabella la riempiamo insieme.

*[Terminale: `scripts/demo1.sh 1`. Circa un minuto. Mentre aspetti, commenta che cosa legge l'agente e che cosa non legge.]*

Run 1. Guardate quanto è veloce. Guardate dove scrive.

*[Alla fine: `scripts/judge.sh <worktree>`. Leggi i verdetti ad alta voce. Poi il controllo a mano: scadenza venerdì, ritorno lunedì.]*

*[Riempi la colonna. Attesi dalla prova: regola nel servizio legacy, due nuove violazioni e `BigDecimal`, domenica contata, CRAP 9,0, giudice rosso, "fatto" non vero.]*

*[Ripeti per 2, x e 3. Circa due minuti ciascuna. Attesi. Run 2: tipi nuovi nel dominio, nessuna violazione, domenica non contata, CRAP 9,0, giudice rosso su formato e CRAP. Run X: classe nuova nel dominio, nessuna violazione, domenica contata, CRAP 6,0, giudice verde. Run 3: tipi nuovi nel dominio, nessuna violazione, domenica non contata, CRAP 6,0, giudice verde.]*

Mentre le run girano, due domande per voi. Nella run X e nella run 3: un sensore fallisce? E che cosa fa l'agente con il messaggio?

Una cosa prima di commentare. Un agente non è deterministico. Una run è un esempio, non una prova. Se oggi una colonna esce diversa dalla prova, è un dato anche quello, e lo discutiamo.

## Slide 40 · What we measured in the rehearsal (4 minuti)

Questi sono i numeri della prova: due o tre sessioni per ogni stato. Confrontateli con quello che abbiamo appena visto.

Run 1: la regola finisce nel servizio legacy, con due violazioni nuove e il denaro in `BigDecimal`. La domenica conta come giorno di ritardo: sbagliato. Da venerdì a lunedì fa 1,50 euro. Gate rosso. Circa un minuto, circa 35 centesimi di dollaro.

Run 2: tipi nuovi nel dominio, nessuna violazione, domenica giusta, 1 euro. Però CRAP 9 e gate rosso. Il doppio del tempo.

Run X: classe nuova nel dominio, nessuna violazione, CRAP 6, gate verde. E la domenica conta: 1,50 euro. Sbagliato.

Run 3: tutto giusto e gate verde.

Quattro risultati diversi. Sbagliato e rosso. Giusto e rosso. Verde e sbagliato. Giusto e verde.

Quello che deve preoccuparvi è il terzo. Verde e sbagliato. Tutti i controlli passano e il programma fa pagare la domenica.

Il campione è piccolo, e lo dice la riga in basso. Leggetelo come un insieme di esempi. Due o tre trial per stato sono pochi per un eval vero: per fidarvi di una percentuale ne servono molti di più.

## Slide 41 · What the rehearsal teaches (4 minuti)

Che cosa impariamo? Quattro cose.

Prima. Le guide portano quello che nessun sensore ha. La run X è verde e sbagliata perché nessuna regola del gate sa che la biblioteca è chiusa la domenica. Lo dice solo il glossario.

Seconda, e questa mi ha sorpreso. I sensori possono fare il lavoro di una guida. Nella run X non c'è `CLAUDE.md`. Io pensavo che l'agente avrebbe scritto come nella run 1 e poi sarebbe stato corretto dal gate. Non è andata così. L'agente ha letto le regole e il gate prima di scrivere codice. La sua prima versione aveva già un port, un `Clock` e i centesimi in `long`. Lo dice lui stesso: "calcolato in centesimi interi, come richiedono le regole di architettura per il denaro".

Terza, che ne segue. Il messaggio di una regola è documentazione. Il testo di `because` è una guida che un programma controlla.

Quarta. Guida e sensore insieme. Nella run 3 a volte l'agente prevede il sensore: "aggiungere un quarto `if` a `handle` avrebbe superato il limite di CRAP di 8". A volte lo incontra: in una sessione il gate è stato rosso una volta su CRAP, l'agente ha corretto il metodo, e il gate è diventato verde.

E il riquadro in basso, sulla run 2. Il codice era giusto e il giudice era rosso. L'agente ha detto "fatto". Niente lo ha obbligato a controllare. Ricordate la nota della slide 4: il ciclo finisce quando il modello non chiede più tool.

## Slide 42 · On a clean code base, the agent needs less (1 minuto)

Un'ultima osservazione, con cautela. In una prova precedente abbiamo usato lo stesso progetto prima di renderlo legacy: dominio immutabile, nessuno stato globale. Tre run, codice corretto e quasi uguale in tutte e tre, nessun mutante sopravvissuto.

Non è un confronto controllato con la tabella di prima: il compito era diverso, il modello era diverso e c'era la mia configurazione personale. Lo dice la riga in basso.

L'idea però regge: il codice che c'è è la prima guida. Un agente continua lo stile che trova, buono o cattivo.

## Slide 43 · Summary (2 minuti)

Riassumo con la cipolla. Il modello risponde a quello che avete scritto: serve il prompt. Il prompt non può portare il progetto: serve il contesto. Il contesto è un consiglio e non un controllo: serve lo harness.

E lo harness è fatto di cose che conoscete: test, regole di architettura, metriche, convenzioni.

Resta un difetto, ed è l'ultima riga. Ogni compito lo avete fatto partire voi, a mano. Avete aspettato, avete giudicato. La prossima volta togliamo la persona da alcuni di questi passi, e vediamo dove deve restare.

## Slide 44 e 45 · Bibliography (nessun tempo)

Le fonti sono qui e nel repository del corso. Sono quasi tutte fonti primarie: leggete almeno Böckeler e l'articolo di Anthropic sul contesto. Il progetto della demo è nella cartella `demo`: provate a rifare le quattro run.
