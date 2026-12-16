# Lezione 2 · Discorso

Testo da dire in aula per `lecture-2.md`. Una sezione per ogni slide. Le righe in corsivo tra parentesi quadre sono azioni, non parole da dire.

## Tempi

| Sezione | Slide | Minuti |
|---|---|---|
| Apertura e riepilogo della lezione 1 | da 1 a 3 | 5 |
| Loop, subagent, grafo e review a strati | da 4 a 12 | 16 |
| Software factory e ciclo di vita | da 13 a 23 | 18 |
| Specifiche: spec driven development, casi d'uso, Gherkin, grilling | da 24 a 31 | 14 |
| Demo 2 | da 32 a 36 | 28 |
| Prove empiriche e ruolo della persona | da 37 a 42 | 15 |
| Messaggio finale, mappa, fonti | da 43 a 47 | 5 |

Totale: 101 minuti, undici più dei 90 disponibili. Per rientrare: riduci la slide 27 su Gherkin a una frase, leggi solo tre righe della slide 9 sui pattern, della slide 17 di' solo il riquadro verde, della slide 19 leggi solo i livelli 3 e 5, e della slide 22 su AI-DLC di' solo lo schema e la nota gialla. Se sei in ritardo alla slide 37, tieni solo la nota gialla delle slide 37 e 38 e vai alla 39.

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

## Slide 8 · A subagent: an agent that an agent starts (2 minuti)

Prima di andare oltre Ralph ci serve un pezzo che nella lezione 1 ho detto in una riga: il subagent. Era la mossa "isolare".

Un subagent è un secondo agente che fa un compito per un genitore. Ha tre proprietà. La prima: ha la sua finestra di contesto. Non vede la conversazione del genitore. Sa solo quello che il genitore scrive nel prompt. La seconda: ha il suo system prompt e i suoi tool. Un revisore può avere solo tool che leggono, e allora non può modificare un file nemmeno per errore. La terza: al genitore torna solo il suo ultimo messaggio. Tutto il resto, i file letti, i tentativi, resta nella finestra del subagent.

Ultima riga, i messaggi. Il genitore può mandare un messaggio a un subagent per fargli continuare il lavoro: il subagent ha ancora il suo contesto. E i subagent che hanno un nome possono mandarsi messaggi tra loro, senza passare dal genitore.

A destra vedete come si definisce in Claude Code: un file Markdown in `.claude/agents/`. In testa il nome, la descrizione, i tool, il modello. Sotto, il system prompt. Il genitore sceglie il subagent dalla descrizione, come per le skill.

Perché serve. Il genitore resta nella smart zone. I subagent possono lavorare insieme. E un revisore con un contesto nuovo non ha scritto il codice: non ha le giustificazioni dell'autore nella finestra.

Il costo. Ogni subagent spende i suoi token e parte senza memoria. E il genitore legge un riassunto: un riassunto può perdere un dettaglio.

## Slide 9 · Patterns with subagents (2 minuti)

Con più agenti si possono costruire forme diverse. Queste sono le più comuni. I nomi vengono in gran parte da un articolo di Anthropic del 2024, "Building effective agents". Gli esempi sono nostri.

Isolare: lo conoscete. Un subagent fa un compito che produce molto output, per esempio esegue i test, e riporta solo i fallimenti.

Catena: uno dopo l'altro. Ognuno riceve l'output del precedente. Implementa, poi rivedi.

Parallelo, in due varianti. Sezioni: parti indipendenti dello stesso compito, insieme. Voti: lo stesso compito più volte, con prompt diversi. I nostri tre revisori sono voti.

Orchestratore e lavoratori: un genitore divide il compito, distribuisce le parti e unisce i risultati. Serve quando non potete sapere prima quali sono le parti.

Valutatore e ottimizzatore: un agente scrive, un altro giudica, in un ciclo. Con un limite, altrimenti non finisce.

Team: qui servono i messaggi della slide precedente. Più agenti alla pari, con una lista di compiti comune, che si scrivono tra loro. Un esempio: tre ipotesi per lo stesso bug, e ogni agente prova a smontare quelle degli altri. In Claude Code è una funzione sperimentale, e costa molto di più.

Due cose da ricordare. I pattern si combinano: il grafo della prossima slide ne usa quattro. E più agenti vuol dire più token e più modi di sbagliare. Usate la forma più semplice che fa il lavoro.

## Slide 10 · From a loop to a graph (2 minuti)

Ralph è un ciclo. Un passo oltre c'è un grafo: dice quali agenti partono, in che ordine, e che cosa si passano. Ci ritrovate quattro pattern della slide precedente: catena, voti, orchestratore, valutatore. Questo è il grafo che useremo nella demo. Prima guardiamo la forma, poi il codice che la realizza.

Leggiamolo dall'alto. Ogni nodo è un subagent. Qui però il genitore non è un agente: è un programma. Un agente legge la coda dei ticket. Poi un ciclo: un ticket alla volta, al massimo sei. Quello è il limite di costo. Per ogni ticket, un agente lo implementa, con i test prima, e fa commit.

*[Indica la barra di fork.]* Poi viene la parte nuova rispetto a Ralph. Tre revisori partono insieme. Ognuno guarda il lavoro con una lente diversa: la specifica, gli standard del repository, e un avversario che prova a rompere il codice. Possono partire insieme perché leggono soltanto. Poi lo scettico prova a confutare i rilievi, poi il rombo. Se un rilievo regge ed è la prima review, si passa dai fixer e si torna su. I fixer modificano file, quindi partono uno dopo l'altro. È un problema di concorrenza che conoscete: lettori insieme, scrittori uno alla volta.

Poi il gate. Se è rosso ci si ferma, senza pull request: una persona deve guardare. Alla fine un agente apre la pull request, con i rilievi rimasti aperti, per la review di una persona.

E il punto più importante per un ingegnere. I cicli e le condizioni di arresto sono fissi. Non sono una decisione di un modello. Abbiamo messo la parte deterministica dove serve il determinismo. I dati invece non passano da un agente all'altro: passano dal repository.

## Slide 11 · The graph, in code (2 minuti)

Lo stesso grafo come codice. È lo script del workflow di Claude Code che useremo nella demo. L'ho semplificato per leggerlo insieme: così com'è non è JavaScript corretto. Il file vero è nel repository.

Due funzioni fanno tutto. `agent()` è un nodo: avvia un subagent. Uno schema rende la sua risposta un valore tipato: è un contratto tra il codice e l'agente. `parallel()` è la barra di fork.

La funzione `review`, in alto, è il fork più lo scettico. Nel ciclo `for` ritrovate il resto: l'agente che implementa, i fixer, la seconda review, una volta sola, il gate, lo `stop`. Ultima riga: la pull request, con un'istruzione esplicita. Non fare il merge, una persona la rivede.

Ecco che cosa vuol dire "fissi": il `for`, lo `if` e lo `stop` sono codice. Nessun modello li decide.

Una domanda che qualcuno di voi si sta facendo: il gate non girava già negli hook? Sì. Lo hook `pre-commit` esegue il gate a ogni commit, anche qui. Lo script però non vede gli hook. Vede solo quello che gli agenti gli dicono. Per questo misura una volta in più, con un agente che non ha scritto il codice. E usa un agente perché questo tipo di script non può eseguire un comando di shell. In un ciclo Bash basterebbe una riga.

## Slide 12 · Layered review: find, refute, fix (2 minuti)

Fermiamoci su questa forma, perché ha un nome: review a strati. Per ogni strato vi dico che cosa succede se manca.

Trovare. Tre revisori insieme, una lente ciascuno. Se ne mettete uno solo, avete un solo insieme di punti ciechi. Tre passaggi dello stesso revisore non aiutano: sbagliano nello stesso modo. Tre lenti diverse hanno buchi diversi. È il modello del formaggio svizzero di James Reason: ogni fetta ha i suoi buchi, e un errore passa solo se i buchi sono allineati.

Confutare. Uno scettico prova a dimostrare che ogni rilievo è falso. Perché serve? Un revisore che è un modello produce anche rilievi falsi. Se un fixer riceve un rilievo falso, modifica codice corretto.

Correggere. Un fixer per ogni rilievo, con un contesto nuovo, e con un test che fallisce prima della correzione. Chi trova non corregge. È la separazione dei ruoli di una code review tra persone.

Ricontrollare, una volta sola. Un revisore trova sempre ancora qualcosa. Senza un limite il ciclo non finisce, e il costo nemmeno. È la condizione di arresto della slide 6, un livello più in basso. Quello che resta va nella pull request.

Il gate. A ogni commit lo hook esegue i sensori. Una correzione può rompere ciò che era verde, e solo un controllo deterministico lo dice.

Ora i due riquadri. Quello verde è la regola di progetto: un programma fa i controlli che un programma può fare. Un agente rivede ciò che richiede giudizio. Nella lezione 1 l'avevamo chiamato sensore inferenziale, e vi avevo detto: lo vediamo nella lezione 2. Eccolo.

Quello giallo è il limite. Tutti gli strati usano lo stesso modello, quindi possono avere lo stesso punto cieco. E nessuno strato trova la domenica della run X, se la specifica non la nomina. Gli strati riducono gli errori. Non sostituiscono la persona.

E una nota di onestà, che trovate in basso: questo è il nostro progetto, non un risultato misurato.

## Slide 13 · The software factory (1 minuto)

Quinto anello. Il modo di fallire: un loop serve una coda. Un'organizzazione ha molte code, molti repository e molte persone.

La risposta: molti loop insieme, con una coda di lavoro all'inizio e un gate di review alla fine.

Osmani: una software factory sono molti loop con il loro harness che girano insieme. Non è un agente più grande. È un organigramma fatto di loop.

## Slide 14 · One expensive box (2 minuti)

Ecco il disegno. Una coda alimenta tre loop, ognuno nel suo harness. I loop mandano l'uscita a un solo gate di review, e da lì in produzione. Una persona possiede il loop esterno: decide che cosa entra nella coda e che cosa esce.

Che cosa sono questi tre loop? Sono tre copie del loop esterno che avete visto in UML: prendi un ticket, avvia un agente, esegui i sensori, fai commit. Qui sono tutti dello stesso tipo: costruiscono. Leggiamo il disegno con tre pattern che conoscete.

Primo, pipes and filters. Coda, build, gate, produzione: una catena di stadi. Ogni stadio fa un solo lavoro e passa l'uscita al successivo.

Secondo, i consumatori in competizione. È un pattern dei sistemi a messaggi: una coda, più consumatori, e ogni messaggio va a un solo consumatore. Qui il messaggio è il ticket. I loop non si parlano, e si incontrano solo al gate.

Terzo, il bulkhead, la paratia stagna di una nave. Ogni loop ha il suo branch, la sua copia del codice e il suo contesto. Se un loop fallisce, gli altri continuano.

Ora l'argomento economico, che non è un pattern. Gli stadi prima del gate costano poco e scalano: aggiungete macchine. Il gate di review è giudizio. È il collo di bottiglia, quindi decide la velocità di tutta la factory. Dieci loop in più davanti a un gate saturo non producono un solo rilascio in più. E se i loop producono più pull request di quelle che il gate legge, il lavoro si accumula: serve un limite alle pull request aperte.

La domanda di ogni factory diventa: in quale punto del gate una persona è necessaria? E attenzione alla prossima slide: vedrete altri loop, ma di un tipo diverso.

## Slide 15 · One gate is not enough: four loops (2 minuti)

Una risposta a quella domanda viene da un'azienda. Andrew Finch lavora in Sonar sulla code review fatta da agenti. La sua tesi: un solo gate non basta. Servono più loop di verifica, uno sopra l'altro. Lui la chiama difesa in profondità.

*[Indica il disegno, da sinistra a destra.]* Le frecce grigie sono la factory di prima: coda, build, gate di merge, produzione. I tre loop di prima sono ora una sola scatola, Build. Le frecce viola sono i quattro loop nuovi. Attenzione alla parola: questi non costruiscono. Sono percorsi di ritorno, cioè feedback. Ognuno ha un sensore diverso, un momento diverso e un punto di rientro diverso. Solo il loop 2 scrive nella coda.

Loop 1, i controlli sulla pull request. Gira a ogni push. Il gate trova un problema, l'agente corregge, i controlli girano di nuovo. È il posto dove correggere costa meno. Riconoscete la forma? Trovare, correggere, ricontrollare. La review a strati di prima è questo loop in piccolo: lì su un ticket, qui su una pull request.

Loop 2, la verifica dopo il deploy. Un agente legge log, metriche e allarmi di produzione. Trova il codice che passa i controlli e fallisce nell'uso vero. L'uscita è un rollback o un nuovo ticket. Finch dice che questo loop è ancora ai primi passi.

Loop 3, la manutenzione. Una scansione di tutto il codice, a orario. Trova ciò che una singola pull request non può mostrare: una regola nata dopo il merge, una vulnerabilità pubblicata dopo, la complessità che cresce piano. L'uscita è una pull request di rimedio, che passa dallo stesso gate.

Loop 4, la conoscenza. Non trova difetti. Raccoglie ciò che review e incidenti insegnano e lo dà agli agenti. Nella lezione 1 le abbiamo chiamate guide: questo loop le tiene aggiornate.

## Slide 16 · The merge gate: risk decides who reads (2 minuti)

Guardiamo il gate da vicino. La domanda era: in quale punto una persona è necessaria?

La risposta breve: non tutto può entrare da solo. Il gate non è un interruttore, verde o rosso. È un punto di giudizio, e il rischio dice quanto giudizio serve.

*[Indica il diagramma, dall'alto.]* Prima la parte automatica, che conoscete: i controlli girano e scrivono le prove sulla pull request. Non il segno verde, le prove: che cosa hanno trovato. Se le prove non bastano, l'agente corregge e si ricomincia. È il loop 1.

*[Indica la tabella.]* Poi il rischio. Questa è la regola che il gruppo di Claude Code, in Anthropic, dice di usare sul proprio codice. Rischio basso: documentazione, funzioni solo interne, aggiunte dietro un feature flag. Nessuna approvazione di una persona, se la review automatica e i controlli di sicurezza sono verdi. Rischio medio: i normali cambiamenti del prodotto e le zone delicate, come la cache o l'aggiornamento automatico. Una persona. Rischio alto: due persone.

Tre regole fanno funzionare la tabella. Il livello dipende dal cambiamento, non da chi lo ha scritto. L'approvazione di un agente non conta come approvazione di una persona. E un'approvazione vale per un solo commit: se arriva un commit nuovo, si approva di nuovo.

Che cosa resta solo alle persone, secondo loro? Decidere se una cosa va costruita. Il codice pericoloso: i pagamenti, l'aggiornamento automatico, la pipeline di CI. L'architettura. E la responsabilità. Cito: una persona risponde di ogni cambiamento che va in produzione, chiunque lo abbia scritto.

Come leggerlo. È il racconto di un gruppo su sé stesso, e quel gruppo vende lo strumento di review. I loro numeri, più del doppio di pull request e il 40 per cento in meno di revert, sono loro. E ricordate la run X: verde e sbagliata. Nessun controllo sapeva che la domenica la biblioteca è chiusa. Per questo chi decide che cosa è "basso rischio" deve essere una persona.

## Slide 17 · A factory sees itself, and improves itself (2 minuti)

Prima di andare avanti, due proprietà che una factory deve avere. Le avete già viste, ma senza nome.

La prima è l'osservabilità. La conoscete dai sistemi distribuiti: capire che cosa ha fatto un sistema, e perché, dai dati che scrive. Qui il sistema da osservare non è il prodotto. È la factory. Per ogni sessione: la traccia delle chiamate agli strumenti, i token, il costo. Per ogni ticket: quanti gate rossi, quanti rilievi, quanti giri di correzione. Per la factory intera: quanto aspetta una pull request davanti al gate. È la misura del collo di bottiglia di prima.

*[Indica la nota gialla.]* Un esempio nostro, che ritroverete tra i numeri della demo. I log della prova non mostrano i passi dentro ogni ticket. Quindi non sappiamo quanti gate rossi ci sono stati. Non lo avevamo misurato, e non possiamo dirvelo.

La seconda è il miglioramento di sé. Un fallimento cambia lo harness, non solo il codice. È il loop 4 di due slide fa. Ed è l'abitudine della lezione 1: l'agente sbaglia, e voi aggiungete un sensore o una guida. In una factory questo passo può farlo un agente: legge i rilievi delle review e gli incidenti, e propone una regola nuova o un test nuovo. La proposta è una pull request, e passa dal gate come tutte le altre.

Ma come sapete che la modifica ha migliorato la factory? Una sessione andata bene non lo dice. Lo strumento lo avete visto nella lezione 1: l'eval. Un sensore controlla il codice di una sessione. Un eval controlla l'agente insieme al suo harness, su molte prove, e gira quando cambiate il prompt, lo harness o il modello. Il gruppo di Claude Code racconta di fare così con il suo revisore automatico: ogni incidente diventa un caso di una raccolta, e ogni modifica al revisore viene misurata su tutta la raccolta. Gli incidenti sono i task dell'eval.

*[Indica il riquadro rosso.]* Il rischio. Un agente che scrive le proprie regole può rendere i suoi controlli più deboli. È il modo più facile per avere un gate verde. Per questo una persona approva ogni modifica ai controlli.

Le due proprietà sono legate: una factory migliora solo ciò che misura. Prima viene l'osservabilità.

## Slide 18 · Light factory, dark factory (2 minuti)

Ci sono due risposte, e hanno un nome che viene dalle fabbriche vere: quelle dove non serve accendere la luce.

Nella factory illuminata una persona legge il codice dove una decisione sbagliata costa cara. Verificano prima i sensori, poi una persona. Il rischio: la review diventa il collo di bottiglia.

Nella factory buia nessuna persona legge il codice. Verificano solo le macchine. Le persone lavorano sulle specifiche e sui controlli. Il rischio lo dice Osmani nella citazione: se le persone smettono di leggere, smettono di capire il vostro software. Lui lo chiama debito di comprensione.

Finch dà una terza posizione: la factory gira in penombra, non al buio. Le luci si abbassano, non si spengono.

Tra la luce e il buio non c'è un salto. C'è una scala.

## Slide 19 · Five levels, from your editor to the dark factory (1 minuto)

Dan Shapiro conta i livelli da 0 a 5, come quelli delle auto a guida autonoma. Partono da zero, quindi sono sei. *[Segui la freccia, da sinistra a destra.]*

Livello 0, la Volvo dei vostri genitori: scrivete voi tutto il codice. Livello 1, il cruise control: date compiti piccoli a uno stagista, un test, un commento. Livello 2, il pilota automatico in autostrada: lavorate in coppia con l'agente, come con un collega. Qui Shapiro avverte: da questo livello in su, ogni livello sembra l'arrivo. Non lo è.

Livello 3, un taxi autonomo con una persona di sicurezza a bordo. Non scrivete più: siete un manager, e passate la giornata a rivedere codice. "La vostra vita sono i diff." Shapiro dice che quasi tutti si fermano qui. Livello 4, il robotaxi: scrivete la specifica, andate via per dodici ore, e poi guardate se i test passano. Livello 5 non è più un'auto: una scatola nera che trasforma specifiche in software. È la factory buia.

Guardate i colori: le schede si scuriscono. A ogni gradino l'agente fa più lavoro, e una persona legge meno codice. Il testo sulla freccia è nostro, non di Shapiro.

## Slide 20 · A dark factory that exists: StrongDM (1 minuto)

Una factory buia esiste. StrongDM, febbraio 2026. Due regole: il codice non deve essere scritto da persone, il codice non deve essere rivisto da persone.

Come sostituiscono la review? Con scenari al posto dei test, tenuti fuori dal codice, così l'agente non può riscriverli. Con cloni dei servizi esterni, per eseguire moltissimi scenari. Con un punteggio al posto di passa o non passa.

Come leggerlo. È un solo gruppo, e il rapporto è il loro. Tutto lo sforzo va nella verifica: una factory buia non toglie l'ingegneria, la sposta sui controlli. E hanno scoperto che l'agente bara: `return true` passa un test stretto.

Per questo corso l'obiettivo è una factory illuminata: loop con un buon harness, e una persona al gate.

## Slide 21 · The AI native lifecycle (2 minuti)

Ultimo anello. Il modo di fallire: una factory costruisce in fretta quello che la coda chiede. Non sa se la coda chiede la cosa giusta.

La risposta: progettare tutto il ciclo di vita attorno agli agenti. Chi decide che cosa costruire. Chi accetta il risultato. Che cosa si scambiano persona e agente a ogni passo.

L'anello esterno non è uno strumento. È un processo, con una persona ai suoi cancelli.

È la stessa cosa di una factory? No. La factory è la macchina. Il ciclo di vita è il processo che dice che cosa costruisce la macchina e chi lo accetta.

Come è fatto un processo di questo tipo? Guardiamo una proposta concreta.

## Slide 22 · One proposal: AI-DLC (2 minuti)

AI-DLC, di AWS, del 2025. Parte da uno schema solo, che si ripete per ogni attività: l'AI prepara un piano, fa domande, e costruisce solo dopo che una persona ha validato.

Le fasi sono tre. *[Indica le righe della tabella.]*

Inception. L'AI parte dall'intento di business e propone requisiti, storie e unità di lavoro. Tutto il gruppo risponde alle domande e valida le proposte. Loro lo chiamano mob elaboration.

Construction. L'AI propone architettura logica, modello di dominio, codice e test. Il gruppo prende le decisioni tecniche e di architettura, in tempo reale. Mob construction.

Operations. L'AI gestisce infrastructure as code e deploy. Il gruppo supervisiona.

Due dettagli. Primo: il contesto resta. Piani, requisiti e artefatti di design sono salvati nel repository, e ogni fase dà più contesto alla successiva. Lo riconoscete: è l'anello del contesto della lezione 1. Secondo: al posto degli sprint ci sono i bolt, cicli di ore o giorni e non di settimane.

Come leggerlo. È il metodo di un fornitore, e il post non riporta misure. Tenete la forma: in ogni fase l'AI propone e una persona decide.

## Slide 23 · The lifecycle on our map (1 minuto)

Mettiamo le tre fasi sulla nostra mappa. Il loop e la factory sono il centro del ciclo di vita. Il ciclo di vita aggiunge un prima e un dopo.

Prima: l'elicitazione dei requisiti. Specifica, grilling, ticket. È la prossima sezione. Qui la persona decide che cosa costruire.

Durante: loop, factory, gate di merge. Qui la persona approva la modifica, quando il rischio non è basso.

Dopo: il deploy, e poi il loop 2 di Finch. Log, metriche e allarmi tornano nella coda. Qui la persona accetta il risultato: risponde al bisogno?

Conoscete già le due parole. Verifica: costruiamo il prodotto nel modo giusto? Lo possono decidere i sensori. Validazione: costruiamo il prodotto giusto? Lo può decidere solo una persona che conosce il bisogno.

Una nota onesta. Il dopo è la parte più giovane. Finch dice che il loop 2 è ai primi passi, il post su AI-DLC dedica una frase alle operations, e la nostra demo 2 si ferma alla pull request.

## Slide 24 · Specifications (1 minuto)

La cipolla è completa. Cambiamo argomento, e ve lo dico in modo esplicito: questa è una sezione nuova.

Guardate che cosa hanno in comune i tre anelli di oggi. Un loop ha bisogno di compiti che un controllo può decidere. Una factory ha bisogno di una coda di lavoro. Un ciclo di vita ha bisogno di una persona che decide che cosa costruire. In tutti e tre i casi la domanda è la stessa: che cosa deve costruire l'agente?

La risposta è la stessa per tutti e tre: una specifica. Non appartiene a un anello. Serve a un solo loop come a una factory intera. All'ingresso dice che cosa fare. All'uscita è il criterio con cui il revisore, e poi la persona, giudicano il risultato.

Le prossime slide sono le tecniche per scriverne una. Due strade, e poi le confrontiamo.

## Slide 25 · Spec driven development (2 minuti)

Il modo più discusso di scrivere una specifica per un agente si chiama spec driven development. L'idea: la specifica è il primo artefatto. Il codice viene da lei.

Due strumenti. GitHub Spec Kit ha cinque comandi: una costituzione del progetto, poi specifica, piano, compiti, implementazione. Ogni funzionalità ha una cartella con i suoi file. La frase che lo riassume è forte: il documento dei requisiti non è una guida per l'implementazione, è la sorgente che genera l'implementazione.

Kiro, di AWS, usa tre file: requisiti, design, compiti. I criteri di accettazione usano EARS, una sintassi per i requisiti: quando succede questo, il sistema deve fare quello. Sotto c'è un nostro esempio sulla biblioteca: quando un socio prenota un libro che è in prestito, il sistema deve aggiungere il socio alla coda di quel libro.

Vi sembra familiare? È analisi dei requisiti con una forma rigida. In tutti e due gli strumenti l'agente scrive la bozza, e voi la rivedete.

## Slide 26 · Spec driven with use cases: the AI Unified Process (2 minuti)

C'è un terzo strumento, e questo lo conoscete già. Si chiama AI Unified Process, di Simon Martinelli. Parte dallo Unified Process: i casi d'uso sono la specifica, e le quattro fasi restano, da Inception a Transition.

A sinistra il diagramma dei casi d'uso, come lo avete disegnato a lezione. Un attore, il socio. Tre casi d'uso: prendere in prestito, restituire, prenotare. E un quarto, pagare la multa, che estende la restituzione: succede solo se c'è un ritardo. In AIUP il diagramma è un file PlantUML nel repository. Accanto ci sono la visione e il modello delle entità, che è un diagramma ER.

A destra la descrizione di un caso d'uso. È un file Markdown, uno per caso d'uso. Leggetelo: attore primario, precondizione, scenario principale a passi numerati, flusso alternativo, regole di business. Il flusso alternativo è il punto di estensione: se la multa non è zero, si passa al caso d'uso del pagamento. Guardate l'ultima riga: una domenica non è mai un giorno di ritardo. È la regola della run X. Qui non sta in un glossario: sta nella specifica, con un identificatore.

Due cose sono nuove rispetto a quello che avete studiato. La prima: la bozza la scrive l'agente, con una skill, e il caso d'uso ha uno stato. Nasce Draft, e arriva a Done. La seconda: ogni test porta il nome del suo caso d'uso, con un'annotazione. Così si può andare dal requisito al test, e dal test al requisito.

Il diagramma e il caso d'uso sono un nostro esempio sulla biblioteca. Hanno le sezioni che il tutorial di AIUP elenca. Noi AIUP non l'abbiamo eseguito.

## Slide 27 · A spec that runs: Gherkin (1 minuto, si può saltare)

*[Se sei in ritardo: di' solo la prima frase e la nota gialla, poi vai avanti.]*

Una parentesi, che vi lascio come spunto. EARS dice che cosa deve fare il sistema. Gherkin aggiunge un esempio con valori veri, in tre parti: dato, quando, allora. Nasce dal Behaviour Driven Development, vent'anni fa.

Leggete lo scenario. Dato un prestito di uno studente che scade un venerdì. Quando il socio restituisce il libro il lunedì dopo. Allora la multa è 1 euro. Sopra c'è la regola: una domenica non è mai un giorno di ritardo.

Sotto c'è Cucumber, che lega ogni passo a un metodo. A quel punto lo scenario è un test, e gira.

Perché ve lo mostro? Per la run X. Verde e sbagliata: da venerdì a lunedì 1,50 euro. Questo scenario chiede 1 euro. La regola della domenica stava in una guida, il glossario. Scritta come scenario diventa un sensore, e il gate la può eseguire. Nella lezione 1 vi ho detto che la conoscenza non è un controllo. Questo è un modo per farla diventare un controllo.

Attenzione a chi scrive lo scenario. Se l'agente scrive lo scenario e il codice, mette lo stesso errore in tutti e due. Lo scenario lo approva la persona. Una risposta del grilling può diventare uno scenario.

Nella demo 2 non c'è. Ve lo lascio come esercizio: chiedete i criteri di accettazione in Gherkin, aggiungete Cucumber al gate, e rifate il compito della run X. Poi ditemi se il gate diventa rosso. Noi non l'abbiamo eseguito.

## Slide 28 · Three levels of "spec driven", and a debate (2 minuti)

La stessa etichetta copre tre cose diverse. La classificazione è di Böckeler.

Spec first: si scrive prima una specifica ben pensata, e la si usa per il compito. Dopo si può buttare.

Spec anchored: la specifica resta dopo il compito, per l'evoluzione e la manutenzione.

Un esempio lo avete appena visto: l'AI Unified Process. Gli autori dicono che è spec anchored, e non spec first. I casi d'uso restano nel repository per tutta la vita del sistema.

Spec as source: la persona modifica solo la specifica e non tocca mai il codice. Il codice è un prodotto generato. Chi conosce il Model Driven Development riconosce la promessa, e anche i suoi problemi.

C'è un dibattito aperto, e ve lo riporto senza chiuderlo. La critica: François Zaninotto lo chiama un passo nella direzione sbagliata. In un suo esempio Spec Kit ha prodotto 8 file e circa 1.300 righe di testo. Böckeler: preferisco rivedere codice che tutti questi file Markdown.

La difesa: Marc Brooker, di AWS, dice che non è waterfall, perché ciò su cui si itera è la specifica, e non l'implementazione.

Le due parti sono d'accordo su un punto: il costo è il testo che una persona deve leggere.

## Slide 29 · A different way: the agent asks, you decide (2 minuti)

C'è un'altra strada. Matt Pocock pubblica il suo modo di lavorare come un insieme di piccole skill. Quattro passi.

Primo, `grill-me`: l'agente vi intervista finché tutte le decisioni sono prese. Decidete voi.

Secondo, `to-spec`: l'agente scrive il risultato dell'intervista come specifica, nell'issue tracker. Lui scrive, voi leggete.

Terzo, `to-tickets`: la specifica diventa ticket. Ogni ticket è una fetta verticale sottile. Voi approvate l'elenco.

Quarto, `implement`: un ticket per ogni contesto nuovo. Usa TDD e poi una code review. Nel nostro workflow la review a strati prende il posto di quella code review. Decidono i sensori, poi voi.

La citazione di Pocock dice perché ha scelto skill piccole. Secondo lui gli strumenti che possiedono il processo vi tolgono il controllo, e rendono difficile correggere i difetti del processo. È la sua tesi, e la trattiamo come tale.

## Slide 30 · Grilling (2 minuti)

Guardiamo il primo passo, che è quello originale. Il testo della skill dice: intervista l'utente senza sosta finché arrivate a una comprensione comune. Disegna un albero di decisioni: ogni decisione apre le decisioni che ne dipendono.

E la seconda citazione è una divisione dei ruoli molto pulita. Trovare i fatti è compito dell'agente, mai dell'utente. Le decisioni sono dell'utente: l'agente le presenta una per una e aspetta.

Perché funziona? Tornate alla lezione 1: il modello riempie ogni vuoto con una risposta probabile. Il grilling trasforma i vuoti in domande. Ogni domanda arriva con una risposta consigliata, quindi decidete in fretta. E la specifica registra le vostre decisioni. Nella nostra prova erano 108 righe. Meno di 1.300, ma non poche.

La nota dà il nome giusto alla cosa. Questa è elicitazione dei requisiti. L'agente è l'analista. Voi siete lo stakeholder. Avete fatto questo esercizio con un proponente: ora siete dall'altra parte del tavolo.

## Slide 31 · Two ways, compared (2 minuti)

Mettiamo le due strade a confronto, in modo equo.

Chi chiede per primo. Negli strumenti spec driven l'agente scrive una bozza e poi vi chiede di chiarire. Nel grilling l'agente chiede prima, e poi scrive.

Che cosa rivedete. 8 file e 1.300 righe in un esempio pubblico. Una specifica di 108 righe e 4 ticket nella nostra prova.

Chi possiede il processo. Pocock dice: lo strumento. Spec Kit risponde che il processo si può personalizzare.

Il rischio principale, ed è la riga da ricordare. Da una parte: approvate testo che non avete letto. Dall'altra: dite sì troppo in fretta a una risposta consigliata.

E la nota, per onestà. Tutte e due le strade scrivono una specifica. Noi abbiamo misurato solo la colonna di destra. La colonna di sinistra viene dalle fonti.

## Slide 32 · Demo 2: from a need to a pull request (2 minuti)

Passiamo alla demo. Partiamo da un bisogno, in una frase: un socio vuole prenotare un libro che è in prestito, per averlo quando torna.

Non è ancora un requisito. *[Chiedi all'aula]* Quante domande vi vengono in mente? Tenetele, tra poco le confrontiamo con quelle dell'agente.

Il codice è la biblioteca della demo 1, nello stato della run 3: guide, sensori, gate. In più ci sono sette skill e lo script del workflow che abbiamo letto.

Cinque passi. Il grilling: il primo giro lo facciamo dal vivo, e rispondo io. Gli altri due sono registrati. Poi la specifica, come issue su GitHub. Poi i ticket: quattro issue con i loro blocchi. Poi il workflow, registrato, perché dura diversi minuti: un agente nuovo per ogni ticket, la review a strati, il gate. Infine la pull request, che una persona rivede.

## Slide 33 · One question of the grilling (10 minuti, con il grilling dal vivo)

*[Terminale: `scripts/demo2.sh`. L'agente legge il codice e il glossario, poi fa le prime domande. Rispondi ad alta voce e spiega ogni risposta. Fermati dopo il primo giro.]*

Mentre aspettiamo, guardate che cosa fa prima di chiedere: legge. Trova i fatti da solo.

*[Dopo il primo giro torna alla slide.]*

Questa è una domanda della prova. L'agente propone: nessun limite alle prenotazioni per socio. E spiega perché: un limite è una regola di business che il glossario non nomina, quindi non la invento.

Tre osservazioni. L'agente ha letto il codice e il glossario prima di chiedere. Ha trovato un vuoto e non lo ha riempito: lo ha fatto diventare una domanda. E la risposta consigliata era ragionevole. La persona l'ha rifiutata: al massimo tre prenotazioni attive. Quella regola era solo nella testa della persona.

Confrontate con "Add late fees" della lezione 1. Lì il modello sceglieva da solo. Qui chiede.

E la nota: nel terzo giro l'agente ha fatto una domanda che non avevamo preparato. Il giorno del ritorno conta nei tre giorni di apertura in cui il libro resta riservato? È una buona domanda. Un analista esperto l'avrebbe fatta.

## Slide 34 · What to watch (10 minuti, con il resto della demo)

Vi do le domande da tenere davanti mentre guardiamo il resto.

*[Mostra i giri 2 e 3: registrazione, oppure i log della prova.]*

Nel grilling. Quali domande non vi aspettavate? Quali hanno bisogno del glossario? Chi prende ogni decisione?

*[Browser: issue #1 su GitHub. Scorri le user story. Poi le issue da #2 a #5 e i loro blocchi.]*

Nella specifica e nei ticket. Ogni ticket è una fetta verticale? Un test può decidere ogni criterio di accettazione?

*[Mostra il workflow: registrazione, oppure i commit del branch con `Refs #n` nel messaggio.]*

Nel workflow. Il contesto è nuovo per ogni ticket? Quali rilievi confuta lo scettico? Chi esegue il gate, e quando? Dove sta lo stato del loop?

*[Browser: pull request #6. Mostra il numero di file e di righe.]*

Nella pull request. Quanto deve leggere la persona? Quali rilievi restano aperti? E la domanda della run X: c'è un risultato verde e sbagliato?

Prima dei numeri: quante domande secondo voi, prima della prima riga di codice?

## Slide 35 · What we measured in the rehearsal (3 minuti)

I numeri della prova. È una sola esecuzione: un campione di uno.

Grilling: tre giri, 24 domande. Circa 25 secondi di tempo dell'agente per ogni giro. Il tempo lungo è quello della persona che pensa.

Specifica: 28 user story, 108 righe. Prima di scriverla l'agente ha chiesto conferma su dove agganciare i test.

Ticket: quattro fette verticali, da 8 a 12 criteri di accettazione ciascuna, con le dipendenze tra loro. Questi tre passi sono costati 83 centesimi di dollaro.

Workflow. La prima esecuzione ha fatto due ticket, circa quattro minuti l'uno, e poi la sessione si è fermata. Tra poco vi dico perché. La seconda ha fatto gli altri due e ha aperto la pull request. In tutto poco meno di cinque dollari.

Gate finale, eseguito da noi: verde. 60 test, 70 mutanti su 70 uccisi, CRAP peggiore 7.

Pull request: aperta, non unita. 505 righe di codice e 784 di test.

Due precisazioni che trovate in basso. Nella prova le risposte venivano da un copione che avevo approvato prima. Nel terzo giro il copione accettava le risposte consigliate. E il workflow di quella prova non aveva la review a strati: un agente implementava il ticket e chiamava da solo la code review, poi un secondo agente eseguiva il gate. Questi numeri sono di quella versione.

## Slide 36 · What the demo shows (3 minuti)

Quattro lezioni.

Le domande portano le decisioni. 24 domande prima della prima riga di codice. Però guardate il dettaglio che vi ho appena detto: nel terzo giro un copione ha detto sì a ogni raccomandazione. È esattamente il rischio di questo modo di lavorare. Un sì veloce non è una decisione.

Il loop si è fermato, ed è stato utile. In modalità senza interazione il lavoro in background viene fermato dieci minuti dopo l'ultimo turno. Una seconda esecuzione avrebbe rifatto i primi due ticket. La correzione: la coda legge i messaggi di commit e riparte dal ticket giusto. Lo stato di un loop sta in Git e nel tracker, non in una finestra di contesto. Lo avevamo detto in teoria. Qui lo abbiamo pagato in pratica.

Il gate non è un resoconto. Nella prova un secondo agente ha eseguito il gate dopo ogni ticket. Poi lo abbiamo eseguito noi. Nessun sensore è stato modificato.

L'ultimo gate è una persona. La pull request aspetta. Il servizio legacy è cambiato in due punti, attraverso un port nuovo. Tre test nominano la regola della domenica. La funzionalità è giusta? Solo la review può dirlo.

E c'è una riga in basso che voglio leggere, perché è un esempio del metodo. Una review ha trovato che la prima versione dello script apriva una pull request anche dopo un gate rosso. L'abbiamo corretta. Poi abbiamo aggiunto la review a strati. Lo script di oggi non è ancora passato da una prova. Ve lo dico perché anche lo harness ha i suoi difetti, e si trovano leggendo.

## Slide 37 · The evidence: speed (3 minuti)

Finora vi ho mostrato due demo. Due demo non sono una prova. Che cosa dicono gli studi?

Sulla velocità, quattro studi. Peng e colleghi, 2023: un esperimento con 95 sviluppatori e un compito nuovo. Con l'assistente, il 55,8% più veloci. Cui e colleghi, 2025: tre esperimenti in azienda, quasi 5.000 sviluppatori. Il 26% di compiti completati in più.

Poi METR, 2025. Sedici sviluppatori esperti, issue vere, nei loro repository. Con l'AI erano il 19% più lenti. E credevano di essere stati il 20% più veloci.

METR ha ripetuto lo studio nel 2026 con agenti più recenti. I dati grezzi dicono dal 4 al 18% più veloci, ma gli intervalli comprendono lo zero. METR stessa lo chiama un segnale inaffidabile.

Che cosa concludere? Il guadagno dipende dal compito, dal codice e dall'anno. E c'è un fatto che non dipende dall'anno: gli sviluppatori non sono riusciti a sentire la differenza.

## Slide 38 · The evidence: delivery and quality (3 minuti)

Velocità di scrittura non vuol dire consegna. Guardiamo più a valle.

DORA 2024, un sondaggio: per ogni 25% in più di adozione dell'AI, il throughput scende dell'1,5% e la stabilità del 7,2%. DORA 2025: il throughput ora migliora. L'instabilità cresce ancora. Sono sondaggi: correlazione, non causa.

Due studi su repository open source. He e colleghi: nei progetti che adottano Cursor la velocità aumenta in modo transitorio, mentre avvisi e complessità aumentano in modo persistente. Agarwal e colleghi, sugli agenti: avvisi su di circa il 18%, complessità cognitiva su di circa il 39%.

Uno studio in senso contrario, e lo metto apposta. Borg e colleghi, 151 partecipanti: il codice scritto con l'AI non era più difficile da modificare dopo.

E la sicurezza. Perry e colleghi: SQL injection nel 36% dei casi con l'AI, nel 7% senza. Il gruppo con l'AI era anche più sicuro di sé.

In sintesi: due studi vedono prima più produzione e poi più complessità. Uno non trova un costo.

## Slide 39 · The evidence: learning (3 minuti)

Questo studio riguarda voi più degli altri. Shen e Tamkin, di Anthropic, 2026. Un esperimento.

52 sviluppatori, 26 per gruppo. Imparano una libreria nuova per loro, con o senza un assistente. Poi fanno un quiz, senza AI.

Il gruppo con l'assistente ha preso 4,15 punti in meno su 27. Circa 15 punti percentuali in meno.

La frase degli autori: la produttività aumentata dall'AI non è una scorciatoia per la competenza.

C'è una seconda analisi, più interessante. Contava come usavano l'assistente. Chi delegava il compito aveva i punteggi più bassi. Chi chiedeva spiegazioni e concetti aveva punteggi più alti.

Con due cautele. Gli autori dicono che questa seconda analisi non mostra un legame causale. Il campione è piccolo, e il quiz veniva subito dopo il compito. E lo studio usava un assistente in chat, non un agente.

## Slide 40 · How to read this evidence (2 minuti)

Come si legge tutto questo? Prima i limiti.

Gli strumenti cambiano più in fretta degli studi. METR dice del suo risultato del 2025: questi risultati sono superati. I campioni sono piccoli, oppure sono sondaggi. La maggior parte degli studi misura assistenti. Pochi misurano agenti, e nessuno misura uno harness. E la velocità è facile da misurare. Qualità e apprendimento no.

Poi quello che regge.

Quello che uno riferisce di sé non è una misura. METR: più lenti, e convinti di essere più veloci. Perry: meno sicuri, e più fiduciosi.

Il contesto decide. Lo stesso strumento aiuta in un posto e fa danni in un altro.

Dove gli studi hanno misurato un costo, è arrivato dopo la velocità.

E la frase di DORA, che tiene insieme le due lezioni: il ruolo principale dell'AI è quello di un amplificatore. Ingrandisce i punti di forza delle organizzazioni che lavorano bene e le disfunzioni di quelle in difficoltà.

## Slide 41 · What stays with the person (2 minuti)

Abbiamo tolto la persona da molti passi. Che cosa le resta? Cinque cose.

Il giudizio. È la cosa giusta da costruire? Il design è buono, o solo permesso?

La conoscenza del dominio. Nella run X tutti i sensori erano verdi, e una domenica costava soldi. Solo una persona che conosce la biblioteca può vederlo.

La responsabilità. Un agente non può rispondere di un guasto in produzione. Voi approvate il cambiamento, quindi ne rispondete voi.

Il perché. L'intento del prodotto, i compromessi, le decisioni di business. Il loop della conoscenza parte da una persona.

L'apprendimento. Non potete rivedere ciò che non capite.

Osmani elenca quello che è vostro: decidere se è il modo giusto di affrontare il problema, verificare che diagnosi e implementazione siano solide, approvare il cambiamento, e portare le conseguenze di un errore.

Il riquadro è la mia tesi. La persona è il cancello esterno della cipolla. Non è un limite degli strumenti di oggi. È la definizione di responsabilità.

## Slide 42 · While you are still learning (2 minuti)

Voi siete in una posizione particolare: state ancora imparando. Quindi qualche consiglio pratico. Sono consigli nostri, e seguono dagli studi e dalle due demo.

Che cosa fare. Scrivete voi la soluzione quando lo scopo è imparare l'argomento. Chiedete all'agente di spiegare, e di farvi domande: il grilling è anche un modo di studiare. Leggete ogni riga di cui fate commit. Se non sapete spiegarla, non fate commit. Costruite prima lo harness: test, regole, un gate. Poi date lavoro all'agente. E fate una previsione prima di guardare il risultato, poi confrontate. Lo avete fatto in queste due lezioni.

Che cosa non fare. Non delegate un compito che non sapreste fare voi: non potete giudicare il risultato. Non accettate "è verde" come "è corretto". Non misuratevi da quanto vi sentite veloci.

E per il vostro progetto. Decidete voi come usare un agente. Dite che cosa avete fatto e che cosa avete controllato. Anche questo è ingegneria.

## Slide 43 · Statement (1 minuto)

*[Leggi la frase. Pausa.]*

Un agente amplifica l'ingegneria che avete già.

Se avete requisiti chiari, test, un'architettura e un glossario, l'agente lavora dentro a tutto questo e vi rende più forti. Se non li avete, amplifica la loro assenza. Lo avete visto con quattro repository e lo stesso modello.

## Slide 44 · Two lectures, one map (2 minuti)

Chiudo con la mappa completa. Per ogni anello: a quale difetto risponde, e con che cosa lo costruite.

Il prompt, con i requisiti. Il contesto, con documentazione, glossario e diagrammi UML. Lo harness, con test, regole di architettura e un gate. Il loop, con compiti piccoli, un contesto nuovo e una condizione di arresto. La factory, con molti loop e un solo gate di review. Il ciclo di vita, con l'elicitazione dei requisiti prima e la validazione dopo.

Guardate la colonna di destra. Non c'è una voce che non abbiate già incontrato in questo corso.

E l'ultima frase: ogni anello esterno vale quanto gli anelli che contiene. Voi decidete che cosa costruire, e voi lo accettate.

*[Domande.]*

## Slide da 45 a 47 · Sources (2 minuti)

Le fonti sono divise in tre gruppi: loop e factory, ciclo di vita, prove empiriche. Se ne leggete tre, leggete Osmani sulle factory, Böckeler sullo spec driven development e lo studio di Shen e Tamkin. Il repository del corso contiene tutto quello che avete visto: le slide, il progetto, gli script delle due demo, le issue e la pull request.
