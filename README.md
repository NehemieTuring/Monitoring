# NT-MANAGE - Système de Monitoring et de Productivité

## 📌 Présentation du Projet
**NT-MANAGE** est une application de bureau puissante et intuitive conçue pour optimiser la gestion du temps et la productivité personnelle. Basée sur la célèbre **Matrice d'Eisenhower**, elle permet de hiérarchiser les tâches en fonction de leur importance et de leur urgence, tout en offrant des outils avancés de suivi et de planification.

L'application est développée en **Java 17** avec **JavaFX** pour une interface moderne et fluide, et utilise **SQLite** pour une gestion de données locale, rapide et sécurisée.

---

## 🚀 Fonctionnalités Clés
- **Matrice d'Eisenhower** : Classement dynamique des tâches (Important/Urgent).
- **Gestion des Objectifs** : Définition de buts à long terme avec suivi de progression.
- **Sessions de Travail** : Création de sessions chronométrées pour rester concentré sur des tâches spécifiques.
- **Planning Hebdomadaire** : Emploi du temps intégré pour organiser ses journées.
- **Tableau de Bord (Dashboard)** : Visualisation globale de l'état d'avancement et des statistiques de productivité.
- **Système de Notifications** : Rappels automatiques ou manuels pour ne jamais manquer une échéance.
- **Journal des Réalisations** : Historique des succès et des travaux accomplis.
- **Règles de Productivité** : Espace pour définir ses propres principes de travail.
- **Export PDF/JSON** : Sauvegarde et partage des listes de tâches et rapports.

---

## 🛠️ Stack Technique
- **Langage** : Java 17
- **Interface Graphique** : JavaFX 17.0.6
- **Base de Données** : SQLite (JDBC)
- **Gestionnaire de Dépendances** : Maven
- **Bibliothèques Clés** :
    - `Gson` (Traitement JSON)
    - `PDFBox` (Génération de rapports PDF)
    - `Ikonli` (Packs d'icônes Material Design)

---

## 💻 Lancer le Projet (Développement)

### Prérequis
- **JDK 17** ou supérieur installé.
- **Maven** installé.

### Étapes pour lancer l'application :
1. Clonez le dépôt ou ouvrez le dossier du projet.
2. Dans un terminal à la racine du projet, exécutez la commande suivante pour compiler et lancer :
   ```bash
   mvn clean javafx:run
   ```
3. Alternativement, vous pouvez exécuter la classe `com.monitoring.Launcher` depuis votre IDE préféré (IntelliJ IDEA, Eclipse, VS Code).

---

## 📦 Installation de l'Exécutable

L'exécutable Windows est disponible dans le dossier `dist`.

### Emplacement :
`D:\@Discipline\Projet\Monitoring\dist\NT-MANAGE-1.0.exe`

### Procédure d'installation/utilisation :
1. **Accès** : Rendez-vous dans le dossier `dist`.
2. **Lancement** : Double-cliquez sur `NT-MANAGE-1.0.exe`.
3. **Note** : L'application est portable. Vous pouvez copier cet exécutable n'importe où sur votre ordinateur pour l'utiliser sans installation complexe.
4. **Base de données** : Lors du premier lancement, l'application générera automatiquement le fichier `eisenhower.db` s'il n'est pas présent, afin de stocker vos données localement.

---

## 📁 Structure du Projet
- `src/main/java` : Code source Java (Controllers, Models, DAO, Services).
- `src/main/resources/com/monitoring/fxml` : Fichiers d'interface utilisateur (JavaFX).
- `src/main/resources/com/monitoring/css` : Feuilles de style pour le design.
- `src/main/resources/sql` : Scripts d'initialisation de la base de données.
- `dist/` : Dossier contenant l'exécutable final.
- `pom.xml` : Configuration Maven et dépendances.

---
*Développé pour optimiser chaque minute de votre journée.*
