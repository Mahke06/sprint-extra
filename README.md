# Sprint 1 — Gestion des patients (MonFramework2)

Application **servlet/JSP** utilisant **`MonFramework2.jar`**, recompilé depuis le code source de
`sprint10-bis/frameworkako` (qui ajoute la gestion des rôles directement dans `@Auth`).
Tout le code est contenu dans ce dossier ; les frameworks d'origine ne sont jamais modifiés.

Fonctionnalités : CRUD patient, identifiant unique (UUID) généré automatiquement et jamais modifié,
authentification login/mot de passe et deux rôles (`MEDECIN`, `PATIENT`).

## Prérequis

- Java 17+ (testé avec Java 27)
- Maven 3.9+
- Un serveur **Tomcat 10.1+ ou 11** (Servlet Jakarta 6+) pour déployer la WAR

## Construire et lancer

```bash
cd "Sprint 1"
mvn clean package
```

La WAR produite est `target/sante.war`. La déployer sur Tomcat, puis ouvrir
<http://localhost:8080/sante/> → redirection vers la page de connexion.

> Les tests `mvn test` démarrent eux-mêmes un Tomcat 11 embarqué : aucun serveur externe
> n'est nécessaire pour vérifier l'application.

## Comptes de test

| Login | Mot de passe | Rôle |
|---|---|---|
| `medecin1` | `medecin123` | MEDECIN — lecture + création + modification + suppression |
| `patient1` | `patient123` | PATIENT — lecture seule |

Les comptes sont créés au premier lancement si la table `utilisateurs` est vide.
Les mots de passe sont hachés en **PBKDF2 avec sel** (`MotDePasse.java`), sans dépendance externe.

## Parcours de vérification

1. Non connecté : `/patients/liste` renvoie **401**.
2. Se connecter avec `medecin1 / medecin123`.
3. Créer un patient : un UUID est généré et affiché dans la liste et le détail.
4. Modifier le patient : l'UUID **ne change pas**.
5. Supprimer le patient.
6. Se déconnecter puis se connecter avec `patient1 / patient123` : liste et détail visibles,
   aucun bouton Créer/Modifier/Supprimer, `/patients/nouveau` et tout POST renvoient **403**.

## Structure

```
src/main/java/com/example/sante/
├── modele/          Patient, Utilisateur, Role
├── transfert/       FormulairePatient, FormulaireConnexion, ResultatEnregistrement
├── depot/           DepotPatient, DepotUtilisateur (@AccesDonnees, JDBC/H2)
├── service/         ServicePatient, ServiceUtilisateur (@ServiceMetier)
├── controleur/      ControleurPatient, ControleurConnexion (@Controller)
└── util/            BaseDonnees, MotDePasse, Redirection, Html
src/main/webapp/
├── WEB-INF/         web.xml, lib/ (MonFramework2, gson, h2)
├── connexion.jsp
├── redirection.jsp
├── css.jspf
└── patients/        liste.jsp, formulaire.jsp, detail.jsp
lib/                 copie des jars utilises a la compilation
src/test/java/       tests service, controleurs et serveur HTTP embarque
```

## Routes

MonFramework ne gère pas les variables dans l'URL : l'identifiant passe par un paramètre `id`.

| Méthode | URL | Action | Accès |
|---|---|---|---|
| GET | `/` | Redirection selon la session | tous |
| GET | `/connexion` | Page de connexion | tous |
| POST | `/connexion` | Authentification | tous |
| GET | `/deconnexion` | Déconnexion | connectés |
| GET | `/patients/liste` | Liste | MEDECIN, PATIENT |
| GET | `/patients/detail?id=1` | Détail | MEDECIN, PATIENT |
| GET | `/patients/nouveau` | Formulaire de création | MEDECIN |
| GET | `/patients/formulaire?id=1` | Formulaire de modification | MEDECIN |
| POST | `/patients/enregistrer` | Créer ou modifier (champ caché `id`) | MEDECIN |
| POST | `/patients/supprimer` | Supprimer (champ `id`) | MEDECIN |

## Choix techniques

- **MonFramework2** : `@Controller`, `@UrlMapping`, `@Auth(roles = ...)`, `@Injecter`,
  `@ServiceMetier`, `@AccesDonnees` et `ModelAndView`. Le `FrontControllerServlet` est déclaré
  dans `web.xml` avec `auth-session-attribute=utilisateur` et `role-session-attribute=role`.
- **Injection par nom** : les méthodes de contrôleur prennent un seul objet formulaire
  (`FormulairePatient`, `FormulaireConnexion`) ou un `int`/`Session`. La compilation utilise
  l'option `-parameters`, obligatoire pour que le framework lise les noms des paramètres.
- **Peu de paramètres** : 0 ou 1 paramètre métier par méthode ; 2 uniquement pour la connexion
  (formulaire + session). Les dépendances sont injectées avec `@Injecter`.
- **Sécurité** : **gérée par le framework uniquement**. `@Auth` vérifie la session, et
  `@Auth(roles = {"MEDECIN"})` refuse les écritures aux PATIENT avec un **403** — aucun filtre
  maison. La connexion place le rôle (`MEDECIN`/`PATIENT`) dans la session sous la clé `role` ;
  les JSP lisent cette même clé pour masquer les boutons.
- **Redirection** : le framework ne sait pas répondre par un 302, la JSP `redirection.jsp`
  appelle `response.sendRedirect()`.
- **H2 en fichier** (`./data/sante`) par défaut ; surcharge possible avec la propriété JVM
  `-Dsante.jdbc.url=jdbc:h2:mem:test`.
- **Nommage français** : classes, fichiers, packages, méthodes et variables en français.
  Seuls les noms imposés par les frameworks restent en anglais (`pom.xml`, `web.xml`, annotations).

## Tests

```bash
mvn test
```

16 tests : validation et CRUD du service, authentification et rôles, concordance des routes,
des paramètres et des rôles `@Auth` avec MonFramework2, et un parcours HTTP complet sur Tomcat
embarqué (login, création, erreur de validation, modification avec UUID conservé, suppression,
interdictions PATIENT par le framework).

## Checklist Sprint 1

- [x] WAR qui se construit avec Maven
- [x] Tables `patients` et `utilisateurs` créées automatiquement
- [x] CRUD patient avec MonFramework2 (contrôleur / service / dépôt / JSP)
- [x] Identifiant unique généré automatiquement et jamais modifié
- [x] Login obligatoire pour accéder aux pages patient
- [x] Deux rôles avec droits différents, contrôlés par `@Auth(roles = ...)` du framework
- [x] Mots de passe hachés PBKDF2

## Pour le Sprint 2

L'identifiant unique (UUID) est prêt à être utilisé pour le QR Code. La couche service est séparée :
elle pourra être réutilisée par un web service Java appelé depuis la page PHP.
