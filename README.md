# TP Active Record - R3.04 Qualité de Développement

## Auteur / Login

- **Ange Holvec** (`e79363`)

## Contenu du projet

- `src/activeRecord/DBConnection.java` : connexion MySQL (Singleton / Factory)
- `src/activeRecord/Personne.java` : Active Record pour la table `Personne`
- `src/activeRecord/Film.java` : Active Record pour la table `Film`
- `src/activeRecord/RealisateurAbsentException.java` : exception levée si `id_real == -1`
- `src/activeRecord/CompilationMain.java` : vérification de la compilation des méthodes
- `test/activeRecord/` : tests (`TestDBConnection`, `TestPersonne`, `TestFilm`)
