## Objectifs
- Découpler l’UI en FXML + contrôleur dédié.
- Ajouter deux graphiques temps réel (messages/s et trafic par topic).
- Intégrer un panneau de contrôle (Start/Stop serveur, Clear DB, Export logs).

## Implémentation UI (FXML)
- Créer `src/main/resources/ui/MainView.fxml` avec:
  - Barre supérieure: boutons Start, Stop, Clear DB, Export Logs, label de statut.
  - Zone centrale: deux `LineChart` (Messages/s, Trafic par topic).
- Créer `src/main/java/com/streamingplatform/ui/MainController.java` pour:
  - Références FXML (`@FXML`) aux charts, boutons, label.
  - Gestion des événements (start/stop, clear, export).
  - Timer 1s pour rafraîchir les données.
- Adapter `Dashboard.java` pour charger la vue FXML via `FXMLLoader`.

## Graphiques temps réel
- Messages/s:
  - Requête H2: `SELECT COUNT(*) FROM messages WHERE timestamp > DATEADD('SECOND', -1, CURRENT_TIMESTAMP)`.
  - Ajouter un point par seconde, limiter l’historique (ex. 60 points).
- Trafic par topic:
  - Requête H2: `SELECT topic, COUNT(*) FROM messages GROUP BY topic ORDER BY COUNT(*) DESC LIMIT 5`.
  - Actualiser la série à intervalle régulier (1s) avec `Platform.runLater`.

## Panneau de contrôle
- Start/Stop Server:
  - Créer `ServerControlService` (singleton) qui instancie et contrôle `SocketServer`.
  - Ajouter `stop()` côté serveur pour fermeture propre de la socket et du thread.
- Clear DB:
  - Exécuter `DELETE FROM messages` et `DELETE FROM message_stats`.
  - Ajouter confirmation UI (optionnel) et feedback.
- Export Logs:
  - Appeler `DataExporter.exportCSV("logs.csv")` depuis le bouton.

## Infrastructure & Intégration
- `ServerControlService.java` (nouveau): méthodes `start()`, `stop()`, `isRunning()`.
- `SocketServer.java` (existant):
  - Ajouter état `running`, garder référence `ServerSocket`.
  - Implémenter `stop()` pour fermer le port et sortir de la boucle d’acceptation.
- `module-info.java`: pas de changement fonctionnel requis (UI déjà ouverte à JavaFX/FXML). 

## Sécurité & Robustesse
- UI: exécuter les requêtes en arrière-plan, mettre à jour via `Platform.runLater`.
- Gérer les exceptions (Neo4j/MySQL non disponibles) sans bloquer l’UI.
- Ne pas exposer de secrets dans l’UI (utiliser les managers existants).

## Vérification
- Lancer: `mvn exec:java -Dexec.mainClass=com.streamingplatform.Main`.
- Tester TestProducer pour créer du trafic: `mvn exec:java -Dexec.mainClass=com.streamingplatform.TestProducer`.
- Observer:
  - Chart Messages/s: montée en charge pendant l’envoi.
  - Chart Trafic par topic: top 5 mis à jour.
  - Boutons Start/Stop: démarrent/arrêtent le broker (label statut).
  - Clear DB: vide H2, charts retombent à 0.
  - Export Logs: fichier `logs.csv` créé.

## Livrables
- `src/main/resources/ui/MainView.fxml` (nouveau).
- `src/main/java/com/streamingplatform/ui/MainController.java` (nouveau).
- `src/main/java/com/streamingplatform/ui/Dashboard.java` (chargement FXML).
- `src/main/java/com/streamingplatform/service/ServerControlService.java` (nouveau).
- `src/main/java/com/streamingplatform/net/SocketServer.java` (ajout `stop()` + état).

## Extensions possibles
- Paramétrage (port, chemins d’export) via une vue Settings.
- Thème CSS et responsivité.
- BarChart/PieChart pour d’autres métriques et filtres par date/topic.
