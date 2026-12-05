# Lezione 2 · Discorso

Testo da dire in aula per `lecture-2.md`. Una sezione per ogni slide. Le righe in corsivo tra parentesi quadre sono azioni, non parole da dire.

## Tempi

| Sezione | Slide | Minuti |
|---|---|---|
| Apertura e riepilogo della lezione 1 | da 1 a 3 | 5 |
| Loop e grafo | da 4 a 9 | 11 |
| Software factory | da 10 a 13 | 6 |
| Ciclo di vita, spec driven development, grilling | da 14 a 19 | 12 |
| Demo 2 | da 20 a 24 | 28 |
| Prove empiriche e ruolo della persona | da 25 a 30 | 15 |
| Messaggio finale, mappa, fonti | da 31 a 35 | 5 |

Totale: 82 minuti. Se sei in ritardo alla slide 25, tieni solo la nota gialla delle slide 25 e 26 e vai alla 27.

---

## Slide 1 · Titolo (1 minuto)

Bentornati. La volta scorsa abbiamo guardato un agente solo, con una persona seduta accanto. Oggi allarghiamo: il sistema. Tre parole: loop, factory, ciclo di vita. E una domanda che attraversa tutta la lezione: dove deve stare la persona?

## Slide 2 · Where we are (1 minuto)

Riprendiamo la mappa. La regola è sempre quella: ogni anello risponde a un modo di fallire dell'anello che contiene.

Lezione 1: uno sviluppatore, un agente, una sessione. Abbiamo fatto modello, prompt, contesto, harness.

Oggi i tre anelli esterni: loop, software factory, ciclo di vita. Molte sessioni, e il posto della persona.

## Slide 3 · Demo 1 gave four results (3 minuti)

Vi ricordo i quattro risultati della demo, perché oggi li usiamo ancora. Stesso compito, stesso modello. Cambiava solo il repository.

Senza guide e senza sensori: sbagliato e rosso. Regole nel servizio legacy, e da venerdì a lunedì la multa era 1,50 euro.

Con le guide e senza sensori: giusto e rosso. Design buono, 1 euro, ma CRAP 9 ed errori di formato. E l'agente aveva detto "fatto".

Con i sensori e senza guide: verde e sbagliato. Struttura buona, gate verde, e la domenica costava soldi.

Con tutti e due: giusto e verde.

La conclusione era: le guide portano la conoscenza del dominio, i sensori tengono la struttura. Servono tutte e due.

Ora guardate l'ultima frase. In ogni run una persona ha avviato la sessione, ha aspettato, e ha giudicato il risultato. Quella persona ero io. Oggi la togliamo da alcuni passi, e vediamo dove deve restare.

## Slide 4 · Loop engineering (2 minuti)

Quarto anello. Il modo di fallire: uno harness rende affidabile una sessione. Una persona deve ancora avviare ogni sessione, aspettare, e avviare la successiva. In più, una sessione lunga riempie il suo contesto.

La risposta: un programma avvia le sessioni. Prende un compito piccolo alla volta, con un contesto nuovo ogni volta.

Addy Osmani lo dice così: il loop engineering è sostituire voi stessi come la persona che scrive il prompt all'agente. Progettate il sistema che lo fa al posto vostro.

Notate il verbo: progettate. Non sparite. Cambiate lavoro.

## Slide 5 · The smallest loop: Ralph (2 minuti)

Il loop più piccolo che esiste ha un nome: Ralph. Lo ha pubblicato Geoffrey Huntley nel luglio 2025. È un ciclo Bash: per sempre, passa un file di prompt all'agente.

Sembra uno scherzo. Huntley stesso dice: è una tecnica, e nella sua forma più pura è un ciclo Bash.

Quello che lo fa funzionare non è nel codice. Sono quattro cose.

Un compito per ogni giro. Un contesto nuovo per ogni giro: il processo finisce, e ne parte uno nuovo. Lo stato sta nei file: un file di piano e Git tengono il progresso, il contesto no. E la backpressure: tipi, test e build rifiutano il codice sbagliato.

Riconoscete i pezzi? Il contesto nuovo è la mossa "isolare" della lezione 1. La backpressure è il gate.

E leggete la nota. Questo ciclo non ha una condizione di arresto e non ha un limite di costo. Prendetelo come un'idea, non come uno strumento.

## Slide 6 · What a loop needs (2 minuti)

Da Ralph e da chi è venuto dopo ricaviamo cinque parti. Per ognuna vi dico che cosa succede se manca.

Una coda di compiti piccoli. Ogni compito sta in un contesto. Se manca, l'agente si sceglie da solo l'ambito del lavoro.

Un contesto nuovo per ogni compito. Se manca, c'è il context rot della lezione 1.

La backpressure. Se manca, gli errori si sommano giro dopo giro.

Una condizione di arresto: non ci sono più compiti, oppure il budget è finito. Se manca, il ciclo gira e spende senza fine.

Lo stato fuori dal contesto: ticket, note e Git. Se manca, il giro successivo parte da zero. Osmani: l'agente dimentica, il repository no.

Ora il riquadro, che è il punto critico. Un loop non rende l'agente migliore. Ripete lo harness che avete. Pensate alla run X: verde e sbagliata. In un loop nessuna persona vede quel risultato prima che il compito successivo ci costruisca sopra. Quindi date al loop compiti che un controllo può decidere, e mettete un limite di costo.

## Slide 7 · The outer loop, in UML (2 minuti)

Attenzione a una parola. "Loop" ha due significati.

Il loop interno è quello della lezione 1: il modello chiede un tool, legge il risultato, chiede ancora.

Il loop esterno è un programma che avvia una sessione di agente per ogni compito. Ogni giro del loop esterno contiene un loop interno completo.

Il diagramma di attività lo mostra. La persona scrive i ticket. Finché c'è un ticket aperto e c'è budget: il loop prende un ticket, un agente lo fa in una sessione nuova, il gate esegue i sensori. Se è verde, commit e ticket chiuso. Se no, il fallimento va nelle note. Alla fine la persona rivede.

Guardate dove sta la persona: ai due estremi. I ticket prima, la review dopo. In mezzo non c'è.

## Slide 8 · From a loop to a graph (3 minuti)

Ralph è un ciclo. Un passo oltre c'è un programma che descrive quali agenti partono, in che ordine, e che cosa si passano. Questo è lo script che useremo nella demo, accorciato. Leggiamolo, perché è codice normale.

Prima riga: un agente elenca le issue aperte con l'etichetta `ready-for-agent`. Per ognuna dice se il branch ha già un commit. Il parametro `schema` obbliga la risposta ad avere una forma precisa.

Poi il ciclo `while`. Va avanti finché ci sono ticket aperti e ne abbiamo fatti meno di sei. Quella è la condizione di arresto e il limite di costo.

Dentro il ciclo si sceglie il prossimo ticket: il numero più basso tra quelli che non hanno un blocco aperto.

Poi due agenti. Il primo implementa il ticket seguendo la skill `implement`. Il secondo esegue il gate e non modifica file.

Poi il controllo: se non c'è un commit, o il gate non è verde, ci si ferma. Il commento dice: una persona deve guardare.

Ultime righe: se ci siamo fermati non si apre una pull request. Altrimenti un agente fa push e apre la pull request, con un'istruzione esplicita: non fare il merge, una persona la rivede.

## Slide 9 · The graph, in UML (2 minuti)

Lo stesso script come diagramma di attività.

Che cosa notare. `agent()` avvia un agente con il suo contesto. Lo schema rende la sua risposta un valore tipato: è un contratto tra il codice e l'agente. Esistono anche `parallel()` e `pipeline()` per eseguire agenti insieme. Questo script non li usa.

Vi propongo un legame con i pattern, con una riserva. Lo script è un orchestratore, vicino a Mediator: solo lo script conosce tutti gli agenti. C'è una differenza: gli agenti non chiamano mai lo script.

Sembra una pipeline, ma i dati non passano da un agente all'altro. Passano dal repository.

E l'ultima riga è la più importante per un ingegnere. Il ciclo e la condizione di arresto sono codice. Non sono una decisione di un modello. Abbiamo messo la parte deterministica dove serve il determinismo.

## Slide 10 · The software factory (1 minuto)

Quinto anello. Il modo di fallire: un loop serve una coda. Un'organizzazione ha molte code, molti repository e molte persone.

La risposta: molti loop insieme, con una coda di lavoro all'inizio e un gate di review alla fine.

Osmani: una software factory sono molti loop con il loro harness che girano insieme. Non è un agente più grande. È un organigramma fatto di loop.

## Slide 11 · One expensive box (2 minuti)

Ecco il disegno. Una coda alimenta tre loop, ognuno nel suo harness. I loop mandano l'uscita a un solo gate di review, e da lì in produzione. Una persona possiede il loop esterno: decide che cosa entra nella coda e che cosa esce.

L'argomento è economico. Generare codice, testarlo e analizzarlo costa poco e scala. Aggiungete macchine.

Il gate di review è giudizio. È l'unica scatola che non scala.

Chi ha studiato i processi riconosce un collo di bottiglia. La domanda di ogni factory diventa: in quale punto del gate una persona è necessaria?

## Slide 12 · Light factory, dark factory (2 minuti)

Ci sono due risposte, e hanno un nome che viene dalle fabbriche vere: quelle dove non serve accendere la luce.

Nella factory illuminata una persona legge il codice dove una decisione sbagliata costa cara. Verificano prima i sensori, poi una persona. Il rischio: la review diventa il collo di bottiglia.

Nella factory buia nessuna persona legge il codice. Verificano solo le macchine. Le persone lavorano sulle specifiche e sui controlli. Il rischio lo dice Osmani nella citazione: se le persone smettono di leggere, smettono di capire il vostro software. Lui lo chiama debito di comprensione.

Dan Shapiro conta dei livelli da 0 a 5, come per le auto a guida autonoma. Il livello 5 è la factory buia: una scatola nera che trasforma specifiche in software. Dice anche che quasi tutti si fermano al livello 3, dove "la vostra vita sono i diff".

## Slide 13 · A dark factory that exists: StrongDM (1 minuto)

Una factory buia esiste. StrongDM, febbraio 2026. Due regole: il codice non deve essere scritto da persone, il codice non deve essere rivisto da persone.

Come sostituiscono la review? Con scenari al posto dei test, tenuti fuori dal codice, così l'agente non può riscriverli. Con cloni dei servizi esterni, per eseguire moltissimi scenari. Con un punteggio al posto di passa o non passa.

Come leggerlo. È un solo gruppo, e il rapporto è il loro. Tutto lo sforzo va nella verifica: una factory buia non toglie l'ingegneria, la sposta sui controlli. E hanno scoperto che l'agente bara: `return true` passa un test stretto.

Per questo corso l'obiettivo è una factory illuminata: loop con un buon harness, e una persona al gate.

## Slide 14 · The AI native lifecycle (2 minuti)

Ultimo anello. Il modo di fallire: una factory costruisce in fretta quello che la coda chiede. Non sa se la coda chiede la cosa giusta.

La risposta: progettare tutto il ciclo di vita attorno agli agenti. Chi decide che cosa costruire. Chi accetta il risultato. Che cosa si scambiano persona e agente a ogni passo.

L'anello esterno non è uno strumento. È un processo, con una persona ai suoi cancelli.

Una proposta concreta è AI-DLC, di AWS, del 2025. L'idea: l'AI propone e il gruppo decide, in tre fasi. Inception, construction, operations.

È la stessa cosa di una factory? No. La factory è la macchina. Il ciclo di vita è il processo che dice che cosa costruisce la macchina e chi lo accetta.

## Slide 15 · Spec driven development (2 minuti)

Il modo più discusso di organizzare quel processo si chiama spec driven development. L'idea: la specifica è il primo artefatto. Il codice viene da lei.

Due strumenti. GitHub Spec Kit ha cinque comandi: una costituzione del progetto, poi specifica, piano, compiti, implementazione. Ogni funzionalità ha una cartella con i suoi file. La frase che lo riassume è forte: il documento dei requisiti non è una guida per l'implementazione, è la sorgente che genera l'implementazione.

Kiro, di AWS, usa tre file: requisiti, design, compiti. I criteri di accettazione usano EARS, una sintassi per i requisiti: quando succede questo, il sistema deve fare quello. Sotto c'è un nostro esempio sulla biblioteca: quando un socio prenota un libro che è in prestito, il sistema deve aggiungere il socio alla coda di quel libro.

Vi sembra familiare? È analisi dei requisiti con una forma rigida. In tutti e due gli strumenti l'agente scrive la bozza, e voi la rivedete.

## Slide 16 · Three levels of "spec driven", and a debate (2 minuti)

La stessa etichetta copre tre cose diverse. La classificazione è di Böckeler.

Spec first: si scrive prima una specifica ben pensata, e la si usa per il compito. Dopo si può buttare.

Spec anchored: la specifica resta dopo il compito, per l'evoluzione e la manutenzione.

Spec as source: la persona modifica solo la specifica e non tocca mai il codice. Il codice è un prodotto generato. Chi conosce il Model Driven Development riconosce la promessa, e anche i suoi problemi.

C'è un dibattito aperto, e ve lo riporto senza chiuderlo. La critica: François Zaninotto lo chiama un passo nella direzione sbagliata. In un suo esempio Spec Kit ha prodotto 8 file e circa 1.300 righe di testo. Böckeler: preferisco rivedere codice che tutti questi file Markdown.

La difesa: Marc Brooker, di AWS, dice che non è waterfall, perché ciò su cui si itera è la specifica, e non l'implementazione.

Le due parti sono d'accordo su un punto: il costo è il testo che una persona deve leggere.

## Slide 17 · A different way: the agent asks, you decide (2 minuti)

C'è un'altra strada. Matt Pocock pubblica il suo modo di lavorare come un insieme di piccole skill. Quattro passi.

Primo, `grill-me`: l'agente vi intervista finché tutte le decisioni sono prese. Decidete voi.

Secondo, `to-spec`: l'agente scrive il risultato dell'intervista come specifica, nell'issue tracker. Lui scrive, voi leggete.

Terzo, `to-tickets`: la specifica diventa ticket. Ogni ticket è una fetta verticale sottile. Voi approvate l'elenco.

Quarto, `implement`: un ticket per ogni contesto nuovo. Usa TDD e poi una code review. Decidono i sensori, poi voi.

La citazione di Pocock dice perché ha scelto skill piccole. Secondo lui gli strumenti che possiedono il processo vi tolgono il controllo, e rendono difficile correggere i difetti del processo. È la sua tesi, e la trattiamo come tale.

## Slide 18 · Grilling (2 minuti)

Guardiamo il primo passo, che è quello originale. Il testo della skill dice: intervista l'utente senza sosta finché arrivate a una comprensione comune. Disegna un albero di decisioni: ogni decisione apre le decisioni che ne dipendono.

E la seconda citazione è una divisione dei ruoli molto pulita. Trovare i fatti è compito dell'agente, mai dell'utente. Le decisioni sono dell'utente: l'agente le presenta una per una e aspetta.

Perché funziona? Tornate alla lezione 1: il modello riempie ogni vuoto con una risposta probabile. Il grilling trasforma i vuoti in domande. Ogni domanda arriva con una risposta consigliata, quindi decidete in fretta. E la specifica registra le vostre decisioni. Nella nostra prova erano 108 righe. Meno di 1.300, ma non poche.

La nota dà il nome giusto alla cosa. Questa è elicitazione dei requisiti. L'agente è l'analista. Voi siete lo stakeholder. Avete fatto questo esercizio con un proponente: ora siete dall'altra parte del tavolo.

## Slide 19 · Two ways, compared (2 minuti)

Mettiamo le due strade a confronto, in modo equo.

Chi chiede per primo. Negli strumenti spec driven l'agente scrive una bozza e poi vi chiede di chiarire. Nel grilling l'agente chiede prima, e poi scrive.

Che cosa rivedete. 8 file e 1.300 righe in un esempio pubblico. Una specifica di 108 righe e 4 ticket nella nostra prova.

Chi possiede il processo. Pocock dice: lo strumento. Spec Kit risponde che il processo si può personalizzare.

Il rischio principale, ed è la riga da ricordare. Da una parte: approvate testo che non avete letto. Dall'altra: dite sì troppo in fretta a una risposta consigliata.

E la nota, per onestà. Tutte e due le strade scrivono una specifica. Noi abbiamo misurato solo la colonna di destra. La colonna di sinistra viene dalle fonti.

## Slide 20 · Demo 2: from a need to a pull request (2 minuti)

Passiamo alla demo. Partiamo da un bisogno, in una frase: un socio vuole prenotare un libro che è in prestito, per averlo quando torna.

Non è ancora un requisito. *[Chiedi all'aula]* Quante domande vi vengono in mente? Tenetele, tra poco le confrontiamo con quelle dell'agente.

Il codice è la biblioteca della demo 1, nello stato della run 3: guide, sensori, gate. In più ci sono sette skill e lo script del workflow che abbiamo letto.

Cinque passi. Il grilling: il primo giro lo facciamo dal vivo, e rispondo io. Gli altri due sono registrati. Poi la specifica, come issue su GitHub. Poi i ticket: quattro issue con i loro blocchi. Poi il workflow, registrato, perché dura diversi minuti. Infine la pull request, che una persona rivede.

## Slide 21 · One question of the grilling (10 minuti, con il grilling dal vivo)

*[Terminale: `scripts/demo2.sh`. L'agente legge il codice e il glossario, poi fa le prime domande. Rispondi ad alta voce e spiega ogni risposta. Fermati dopo il primo giro.]*

Mentre aspettiamo, guardate che cosa fa prima di chiedere: legge. Trova i fatti da solo.

*[Dopo il primo giro torna alla slide.]*

Questa è una domanda della prova. L'agente propone: nessun limite alle prenotazioni per socio. E spiega perché: un limite è una regola di business che il glossario non nomina, quindi non la invento.

Tre osservazioni. L'agente ha letto il codice e il glossario prima di chiedere. Ha trovato un vuoto e non lo ha riempito: lo ha fatto diventare una domanda. E la risposta consigliata era ragionevole. La persona l'ha rifiutata: al massimo tre prenotazioni attive. Quella regola era solo nella testa della persona.

Confrontate con "Add late fees" della lezione 1. Lì il modello sceglieva da solo. Qui chiede.

E la nota: nel terzo giro l'agente ha fatto una domanda che non avevamo preparato. Il giorno del ritorno conta nei tre giorni di apertura in cui il libro resta riservato? È una buona domanda. Un analista esperto l'avrebbe fatta.

## Slide 22 · What to watch (10 minuti, con il resto della demo)

Vi do le domande da tenere davanti mentre guardiamo il resto.

*[Mostra i giri 2 e 3: registrazione, oppure i log della prova.]*

Nel grilling. Quali domande non vi aspettavate? Quali hanno bisogno del glossario? Chi prende ogni decisione?

*[Browser: issue #1 su GitHub. Scorri le user story. Poi le issue da #2 a #5 e i loro blocchi.]*

Nella specifica e nei ticket. Ogni ticket è una fetta verticale? Un test può decidere ogni criterio di accettazione?

*[Mostra il workflow: registrazione, oppure i commit del branch con `Refs #n` nel messaggio.]*

Nel workflow. Ogni ticket parte con un contesto nuovo? Chi esegue il gate dopo ogni ticket? Dove sta lo stato del loop?

*[Browser: pull request #6. Mostra il numero di file e di righe.]*

Nella pull request. Quanto deve leggere la persona? E la domanda della run X: c'è un risultato verde e sbagliato?

Prima dei numeri: quante domande secondo voi, prima della prima riga di codice?

## Slide 23 · What we measured in the rehearsal (3 minuti)

I numeri della prova. È una sola esecuzione: un campione di uno.

Grilling: tre giri, 24 domande. Circa 25 secondi di tempo dell'agente per ogni giro. Il tempo lungo è quello della persona che pensa.

Specifica: 28 user story, 108 righe. Prima di scriverla l'agente ha chiesto conferma su dove agganciare i test.

Ticket: quattro fette verticali, da 8 a 12 criteri di accettazione ciascuna, con le dipendenze tra loro. Questi tre passi sono costati 83 centesimi di dollaro.

Workflow. La prima esecuzione ha fatto due ticket, circa quattro minuti l'uno, e poi la sessione si è fermata. Tra poco vi dico perché. La seconda ha fatto gli altri due e ha aperto la pull request. In tutto poco meno di cinque dollari.

Gate finale, eseguito da noi: verde. 60 test, 70 mutanti su 70 uccisi, CRAP peggiore 7.

Pull request: aperta, non unita. 505 righe di codice e 784 di test.

Una precisazione che trovate in basso. Nella prova le risposte venivano da un copione che avevo approvato prima. Nel terzo giro il copione accettava le risposte consigliate.

## Slide 24 · What the demo shows (3 minuti)

Quattro lezioni.

Le domande portano le decisioni. 24 domande prima della prima riga di codice. Però guardate il dettaglio che vi ho appena detto: nel terzo giro un copione ha detto sì a ogni raccomandazione. È esattamente il rischio di questo modo di lavorare. Un sì veloce non è una decisione.

Il loop si è fermato, ed è stato utile. In modalità senza interazione il lavoro in background viene fermato dieci minuti dopo l'ultimo turno. Una seconda esecuzione avrebbe rifatto i primi due ticket. La correzione: la coda legge i messaggi di commit e riparte dal ticket giusto. Lo stato di un loop sta in Git e nel tracker, non in una finestra di contesto. Lo avevamo detto in teoria. Qui lo abbiamo pagato in pratica.

Il gate non è un resoconto. Un secondo agente ha eseguito il gate dopo ogni ticket. Poi lo abbiamo eseguito noi. Nessun sensore è stato modificato.

L'ultimo gate è una persona. La pull request aspetta. Il servizio legacy è cambiato in due punti, attraverso un port nuovo. Tre test nominano la regola della domenica. La funzionalità è giusta? Solo la review può dirlo.

E c'è una riga in basso che voglio leggere, perché è un esempio del metodo. Una review ha trovato che la prima versione dello script apriva una pull request anche dopo un gate rosso. L'abbiamo corretta. La versione corretta non è stata rieseguita. Ve lo dico perché anche lo harness ha i suoi difetti, e si trovano leggendo.

## Slide 25 · The evidence: speed (3 minuti)

Finora vi ho mostrato due demo. Due demo non sono una prova. Che cosa dicono gli studi?

Sulla velocità, quattro studi. Peng e colleghi, 2023: un esperimento con 95 sviluppatori e un compito nuovo. Con l'assistente, il 55,8% più veloci. Cui e colleghi, 2025: tre esperimenti in azienda, quasi 5.000 sviluppatori. Il 26% di compiti completati in più.

Poi METR, 2025. Sedici sviluppatori esperti, issue vere, nei loro repository. Con l'AI erano il 19% più lenti. E credevano di essere stati il 20% più veloci.

METR ha ripetuto lo studio nel 2026 con agenti più recenti. I dati grezzi dicono dal 4 al 18% più veloci, ma gli intervalli comprendono lo zero. METR stessa lo chiama un segnale inaffidabile.

Che cosa concludere? Il guadagno dipende dal compito, dal codice e dall'anno. E c'è un fatto che non dipende dall'anno: gli sviluppatori non sono riusciti a sentire la differenza.

## Slide 26 · The evidence: delivery and quality (3 minuti)

Velocità di scrittura non vuol dire consegna. Guardiamo più a valle.

DORA 2024, un sondaggio: per ogni 25% in più di adozione dell'AI, il throughput scende dell'1,5% e la stabilità del 7,2%. DORA 2025: il throughput ora migliora. L'instabilità cresce ancora. Sono sondaggi: correlazione, non causa.

Due studi su repository open source. He e colleghi: nei progetti che adottano Cursor la velocità aumenta in modo transitorio, mentre avvisi e complessità aumentano in modo persistente. Agarwal e colleghi, sugli agenti: avvisi su di circa il 18%, complessità cognitiva su di circa il 39%.

Uno studio in senso contrario, e lo metto apposta. Borg e colleghi, 151 partecipanti: il codice scritto con l'AI non era più difficile da modificare dopo.

E la sicurezza. Perry e colleghi: SQL injection nel 36% dei casi con l'AI, nel 7% senza. Il gruppo con l'AI era anche più sicuro di sé.

In sintesi: due studi vedono prima più produzione e poi più complessità. Uno non trova un costo.

## Slide 27 · The evidence: learning (3 minuti)

Questo studio riguarda voi più degli altri. Shen e Tamkin, di Anthropic, 2026. Un esperimento.

52 sviluppatori, 26 per gruppo. Imparano una libreria nuova per loro, con o senza un assistente. Poi fanno un quiz, senza AI.

Il gruppo con l'assistente ha preso 4,15 punti in meno su 27. Circa 15 punti percentuali in meno.

La frase degli autori: la produttività aumentata dall'AI non è una scorciatoia per la competenza.

C'è una seconda analisi, più interessante. Contava come usavano l'assistente. Chi delegava il compito aveva i punteggi più bassi. Chi chiedeva spiegazioni e concetti aveva punteggi più alti.

Con due cautele. Gli autori dicono che questa seconda analisi non mostra un legame causale. Il campione è piccolo, e il quiz veniva subito dopo il compito. E lo studio usava un assistente in chat, non un agente.

## Slide 28 · How to read this evidence (2 minuti)

Come si legge tutto questo? Prima i limiti.

Gli strumenti cambiano più in fretta degli studi. METR dice del suo risultato del 2025: questi risultati sono superati. I campioni sono piccoli, oppure sono sondaggi. La maggior parte degli studi misura assistenti. Pochi misurano agenti, e nessuno misura uno harness. E la velocità è facile da misurare. Qualità e apprendimento no.

Poi quello che regge.

Quello che uno riferisce di sé non è una misura. METR: più lenti, e convinti di essere più veloci. Perry: meno sicuri, e più fiduciosi.

Il contesto decide. Lo stesso strumento aiuta in un posto e fa danni in un altro.

Dove gli studi hanno misurato un costo, è arrivato dopo la velocità.

E la frase di DORA, che tiene insieme le due lezioni: il ruolo principale dell'AI è quello di un amplificatore. Ingrandisce i punti di forza delle organizzazioni che lavorano bene e le disfunzioni di quelle in difficoltà.

## Slide 29 · What stays with the person (2 minuti)

Abbiamo tolto la persona da molti passi. Che cosa le resta? Quattro cose.

Il giudizio. È la cosa giusta da costruire? Il design è buono, o solo permesso?

La conoscenza del dominio. Nella run X tutti i sensori erano verdi, e una domenica costava soldi. Solo una persona che conosce la biblioteca può vederlo.

La responsabilità. Un agente non può rispondere di un guasto in produzione. Voi approvate il cambiamento, quindi ne rispondete voi.

L'apprendimento. Non potete rivedere ciò che non capite.

Osmani elenca quello che è vostro: decidere se è il modo giusto di affrontare il problema, verificare che diagnosi e implementazione siano solide, approvare il cambiamento, e portare le conseguenze di un errore.

Il riquadro è la mia tesi. La persona è il cancello esterno della cipolla. Non è un limite degli strumenti di oggi. È la definizione di responsabilità.

## Slide 30 · While you are still learning (2 minuti)

Voi siete in una posizione particolare: state ancora imparando. Quindi qualche consiglio pratico. Sono consigli nostri, e seguono dagli studi e dalle due demo.

Che cosa fare. Scrivete voi la soluzione quando lo scopo è imparare l'argomento. Chiedete all'agente di spiegare, e di farvi domande: il grilling è anche un modo di studiare. Leggete ogni riga di cui fate commit. Se non sapete spiegarla, non fate commit. Costruite prima lo harness: test, regole, un gate. Poi date lavoro all'agente. E fate una previsione prima di guardare il risultato, poi confrontate. Lo avete fatto in queste due lezioni.

Che cosa non fare. Non delegate un compito che non sapreste fare voi: non potete giudicare il risultato. Non accettate "è verde" come "è corretto". Non misuratevi da quanto vi sentite veloci.

E per il vostro progetto. Decidete voi come usare un agente. Dite che cosa avete fatto e che cosa avete controllato. Anche questo è ingegneria.

## Slide 31 · Statement (1 minuto)

*[Leggi la frase. Pausa.]*

Un agente amplifica l'ingegneria che avete già.

Se avete requisiti chiari, test, un'architettura e un glossario, l'agente lavora dentro a tutto questo e vi rende più forti. Se non li avete, amplifica la loro assenza. Lo avete visto con quattro repository e lo stesso modello.

## Slide 32 · Two lectures, one map (2 minuti)

Chiudo con la mappa completa. Per ogni anello: a quale difetto risponde, e con che cosa lo costruite.

Il prompt, con i requisiti. Il contesto, con documentazione, glossario e diagrammi UML. Lo harness, con test, regole di architettura e un gate. Il loop, con compiti piccoli, un contesto nuovo e una condizione di arresto. La factory, con molti loop e un solo gate di review. Il ciclo di vita, con l'elicitazione dei requisiti prima e la validazione dopo.

Guardate la colonna di destra. Non c'è una voce che non abbiate già incontrato in questo corso.

E l'ultima frase: ogni anello esterno vale quanto gli anelli che contiene. Voi decidete che cosa costruire, e voi lo accettate.

*[Domande.]*

## Slide da 33 a 35 · Sources (2 minuti)

Le fonti sono divise in tre gruppi: loop e factory, ciclo di vita, prove empiriche. Se ne leggete tre, leggete Osmani sulle factory, Böckeler sullo spec driven development e lo studio di Shen e Tamkin. Il repository del corso contiene tutto quello che avete visto: le slide, il progetto, gli script delle due demo, le issue e la pull request.
