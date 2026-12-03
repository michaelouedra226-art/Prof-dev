package com.example.domain.curriculum

import com.example.domain.model.ErrorPatternRecord

data class PythonKnowledgeEntry(
    val id: String,
    val title: String,
    val sources: String,
    val relatedNotionIds: Set<String>,
    val keywords: Set<String>,
    val mentalModelFr: String,
    val keyConceptsFr: List<String>,
    val canonicalExample: String,
    val commonPitfallsFr: List<String>,
    val socraticQuestionFr: String
)

/**
 * Base de connaissances Python structurée à partir des trois ouvrages de référence fournis :
 * 1. Think Python (2e éd., Allen B. Downey)
 * 2. Python for Everybody (Dr. Charles R. Severance)
 * 3. Introduction to Python Programming (OpenStax)
 */
object PythonKnowledgeBase {

    val corePedagogyCharter: String = """
        RÉFÉRENTIEL PÉDAGOGIQUE PYTHON OFFICIEL (Think Python 2e • Python for Everybody • OpenStax) :
        1. Modèle mental avant syntaxe : explique toujours ce qui se passe en mémoire (étiquette -> objet, type, mutabilité, pile d'appels).
        2. Conventions PEP 8 : noms mnémoniques en snake_case, indentation de 4 espaces, docstrings claires.
        3. Distingue explicitement print() (effet de bord) et return (valeur renvoyée, sinon None), ainsi que les méthodes sur place (sort(), append() -> None) des fonctions qui retournent un nouvel objet (sorted()).
        4. Signale les pièges classiques Python : aliasing de listes, argument par défaut mutable, flottants binaires (0.1 + 0.2), bornes de range/slice (fin exclue), court-circuit gardien.
        5. Débogage scientifique : classe l'erreur (syntaxe / exécution / sémantique), propose la méthode des 4R + recherche par bissection et pose une question socratique courte pour vérifier la compréhension.
    """.trimIndent()

    val entries: List<PythonKnowledgeEntry> = listOf(
        PythonKnowledgeEntry(
            id = "py_kb_variables_types",
            title = "Variables, types, flottants et opérateurs // %",
            sources = "Think Python Ch. 2 • Python for Everybody Ch. 2 • OpenStax Ch. 2-3",
            relatedNotionIds = setOf("python.variables"),
            keywords = setOf(
                "variable", "variables", "type", "types", "int", "float", "str", "bool",
                "assignation", "affectation", "memoire", "mémoire", "flottant", "arrondi",
                "0.1", "0.2", "modulo", "division", "//", "%", "pep8", "snake_case", "input", "conversion"
            ),
            mentalModelFr = "En Python, une variable est une étiquette qui référence un objet typé en mémoire (Diagramme d'état). Réassigner `a = 10` déplace l'étiquette `a` sans modifier un autre nom `b` qui pointait vers `5`.",
            keyConceptsFr = listOf(
                "Les types fondamentaux sont `int`, `float`, `str` et `bool` (vérifiables via `type(x)`).",
                "`/` renvoie toujours un `float`, `//` fait la division entière (quotient) et `%` donne le reste (modulo).",
                "Les flottants binaires peuvent créer de légers écarts d'arrondi (`0.1 + 0.2`) : utilise `round(x, 2)` pour l'affichage ou `math.isclose()` pour comparer.",
                "Respecte PEP 8 : noms mnémoniques en `snake_case`, jamais de mot réservé (`class`, `list`, `str`)."
            ),
            canonicalExample = """
                total_minutes = 135
                heures = total_minutes // 60
                minutes = total_minutes % 60
                print(f"{heures}h{minutes:02d}")  # 2h15
            """.trimIndent(),
            commonPitfallsFr = listOf(
                "Oublier `int(...)` ou `float(...)` autour de `input()`, qui renvoie toujours une `str`.",
                "Confondre `=` (assignation) et `==` (comparaison).",
                "Tester l'égalité stricte sur des calculs flottants (`0.1 + 0.2 == 0.3` est `False`)."
            ),
            socraticQuestionFr = "Si `x = 17`, que renvoient respectivement `x // 5` et `x % 5` ?"
        ),
        PythonKnowledgeEntry(
            id = "py_kb_conditions_logic",
            title = "Conditions, court-circuit et motif gardien",
            sources = "Think Python Ch. 5-6 • Python for Everybody Ch. 3 • OpenStax Ch. 4",
            relatedNotionIds = setOf("python.conditions"),
            keywords = setOf(
                "condition", "conditions", "if", "elif", "else", "booleen", "booléen",
                "and", "or", "not", "court-circuit", "gardien", "guardian", "ternaire",
                "indentation", "comparaison", "==", "!="
            ),
            mentalModelFr = "Python évalue une chaîne `if / elif / else` de haut en bas et exécute uniquement le premier bloc dont la condition est vraie. Avec `and`/`or`, l'évaluation en court-circuit s'arrête dès que le résultat est certain.",
            keyConceptsFr = listOf(
                "Chaque en-tête `if`, `elif`, `else` se termine par `:` et indente son bloc de 4 espaces.",
                "Motif gardien (court-circuit) : `if len(mots) > 0 and mots[0] == 'From':` protège contre `IndexError`.",
                "Expression conditionnelle (ternaire) : `statut = 'Admis' if note >= 10 else 'Ajourné'`."
            ),
            canonicalExample = """
                mots = ligne.split()
                if len(mots) > 0 and mots[0] == "From":
                    print("Expéditeur :", mots[1])
            """.trimIndent(),
            commonPitfallsFr = listOf(
                "Oublier `:` à la fin de `if` / `elif` / `else` (`SyntaxError`).",
                "Écrire `if a == 1 or 2:` au lieu de `if a == 1 or a == 2:` (car `2` est toujours truthy !).",
                "Inverser l'ordre des `elif` (tester `note >= 10` avant `note >= 16` empêche d'atteindre le second)."
            ),
            socraticQuestionFr = "Pourquoi faut-il placer `len(mots) > 0` avant `mots[0] == 'From'` dans le `and` ?"
        ),
        PythonKnowledgeEntry(
            id = "py_kb_loops_idioms",
            title = "Boucles for/while et idiomes d'accumulation",
            sources = "Think Python Ch. 7 • Python for Everybody Ch. 5 • OpenStax Ch. 5",
            relatedNotionIds = setOf("python.loops"),
            keywords = setOf(
                "boucle", "boucles", "for", "while", "range", "break", "continue",
                "accumulateur", "compteur", "somme", "minimum", "maximum", "infini", "infinie", "iteration"
            ),
            mentalModelFr = "`for` parcourt chaque élément d'une séquence finie (itération définie), tandis que `while` répète un bloc tant qu'une condition reste vraie (itération indéfinie).",
            keyConceptsFr = listOf(
                "`range(debut, fin, pas)` inclut `debut` et exclut `fin` (`range(1, 4)` -> `1, 2, 3`).",
                "Idiome min/max sûr (PY4E) : initialise `plus_petit = None` et teste `if plus_petit is None or val < plus_petit:` plutôt que de supposer une borne arbitraire.",
                "`break` quitte la boucle immédiatement ; `continue` passe directement au tour suivant."
            ),
            canonicalExample = """
                plus_grand = None
                for valeur in [9, 41, 12, 3, 74]:
                    if plus_grand is None or valeur > plus_grand:
                        plus_grand = valeur
                print("Max :", plus_grand)  # 74
            """.trimIndent(),
            commonPitfallsFr = listOf(
                "Oublier de faire évoluer la variable de contrôle dans un `while` (boucle infinie).",
                "Initialiser un minimum à `0` quand toutes les valeurs sont positives (le résultat restera `0` !).",
                "Croire que `range(5)` atteint `5`."
            ),
            socraticQuestionFr = "Pourquoi initialiser `plus_petit = None` est-il plus sûr que `plus_petit = 0` ?"
        ),
        PythonKnowledgeEntry(
            id = "py_kb_functions_scope",
            title = "Fonctions, diagramme de pile, return et portée",
            sources = "Think Python Ch. 3 & 6 • Python for Everybody Ch. 4 • OpenStax Ch. 6",
            relatedNotionIds = setOf("python.functions"),
            keywords = setOf(
                "fonction", "fonctions", "def", "return", "none", "parametre", "paramètre",
                "argument", "portee", "portée", "scope", "global", "local", "unboundlocalerror",
                "docstring", "pile", "stack", "default", "mutable"
            ),
            mentalModelFr = "Chaque appel de fonction crée un cadre privé sur la pile d'appels (Stack Diagram) contenant ses variables locales. Quand `return valeur` s'exécute, le cadre disparaît et renvoie l'objet à l'appelant.",
            keyConceptsFr = listOf(
                "Fonction productive (`return`) vs fonction vide (`None`) : `print()` affiche dans la console mais retourne `None`.",
                "Passage par référence d'objet : réassigner un paramètre dans la fonction ne modifie pas l'appelant, mais muter une liste passée en argument affecte l'objet original.",
                "Évite absolument les paramètres par défaut mutables : écris `def ajouter(x, cible=None):` puis `if cible is None: cible = []`."
            ),
            canonicalExample = """
                def ajouter_element(valeur, liste=None):
                    \"\"\"Ajoute une valeur dans une liste sans effet de bord partagé.\"\"\"
                    if liste is None:
                        liste = []
                    liste.append(valeur)
                    return liste
            """.trimIndent(),
            commonPitfallsFr = listOf(
                "Oublier `return` et récupérer `None` dans une variable.",
                "Définir `def f(items=[]):` (la même liste est réutilisée entre tous les appels !).",
                "Lire puis réassigner une variable globale sans `return` explicite (`UnboundLocalError`)."
            ),
            socraticQuestionFr = "Que vaut `res = doubler(4)` si `doubler` contient `print(n * 2)` sans `return` ?"
        ),
        PythonKnowledgeEntry(
            id = "py_kb_recursion_algorithms",
            title = "Récursivité, cas de base et complexité Big-O",
            sources = "Think Python Ch. 5, 6 & Annexe B • OpenStax Ch. 14",
            relatedNotionIds = setOf("python.functions"),
            keywords = setOf(
                "recursivite", "récursivité", "recursion", "récursion", "cas de base", "base case",
                "recursionerror", "factorielle", "fibonacci", "memoisation", "mémoïsation",
                "complexite", "complexité", "big-o", "o(n)", "o(log n)", "binaire"
            ),
            mentalModelFr = "Une fonction récursive empile des sous-appels jusqu'au cas de base (qui ne se rappelle plus lui-même), puis dépile les résultats. Sans cas de base atteint, la pile déborde (`RecursionError`).",
            keyConceptsFr = listOf(
                "Deux piliers obligatoires : un cas de base qui retourne directement, et un appel récursif qui converge vers ce cas.",
                "Garde défensive avec `isinstance(n, int)` et `n >= 0` pour éviter les boucles infinies sur entrées invalides.",
                "Mémoïsation (cache dictionnaire) transforme une récursion exponentielle (ex. Fibonacci) en temps linéaire `O(n)`."
            ),
            canonicalExample = """
                def factorielle(n):
                    if not isinstance(n, int) or n < 0:
                        raise ValueError("Entier positif ou nul requis")
                    if n == 0:
                        return 1
                    return n * factorielle(n - 1)
            """.trimIndent(),
            commonPitfallsFr = listOf(
                "Oublier le cas de base ou ne pas rapprocher l'argument du cas de base (`RecursionError`).",
                "Oublier `return` devant l'appel récursif (`factorielle(n - 1)` sans `return`)."
            ),
            socraticQuestionFr = "Quelle condition garantit que ta fonction récursive finira par s'arrêter ?"
        ),
        PythonKnowledgeEntry(
            id = "py_kb_strings_formatting",
            title = "Chaînes immuables, découpage (slicing) et f-strings",
            sources = "Think Python Ch. 8 • Python for Everybody Ch. 6 • OpenStax Ch. 7",
            relatedNotionIds = setOf("python.strings", "python.variables"),
            keywords = setOf(
                "chaine", "chaîne", "str", "string", "slice", "slicing", "decoupage", "découpage",
                "f-string", "fstring", "format", "immuable", "immutable", "split", "strip",
                "join", "replace", "find", "unicode", "ord", "chr", "[::-1]"
            ),
            mentalModelFr = "Une `str` est immuable : aucune méthode ne la modifie sur place. `.strip()`, `.lower()` ou `.replace()` créent et renvoient toujours une nouvelle chaîne.",
            keyConceptsFr = listOf(
                "Découpage `s[debut:fin:pas]` : `fin` est exclu. `s[::-1]` inverse une chaîne ; `s[-1]` lit le dernier caractère.",
                "Spécificateurs f-string : `f\"{prix:.2f} €\"` (2 décimales), `f\"{n:02d}\"` (zéro devant), `f\"{val:>8}\"` (alignement).",
                "Extraction propre : combine `.find()` + slicing ou `.split()` pour découper sans regex complexe."
            ),
            canonicalExample = """
                email = "  aminata@exemple.org  ".strip()
                domaine = email[email.find("@") + 1:]
                score = 0.875
                print(f"Domaine: {domaine} | Score: {score:.1%}")
            """.trimIndent(),
            commonPitfallsFr = listOf(
                "Essayer `texte[0] = 'A'` (`TypeError: 'str' object does not support item assignment`).",
                "Écrire `texte.strip()` sans réassigner `texte = texte.strip()`."
            ),
            socraticQuestionFr = "Pourquoi faut-il écrire `nom = nom.strip()` alors que pour une liste `l.append(x)` suffit ?"
        ),
        PythonKnowledgeEntry(
            id = "py_kb_lists_aliasing",
            title = "Listes mutables, aliasing vs copie et compréhensions",
            sources = "Think Python Ch. 10 & 19 • Python for Everybody Ch. 8 • OpenStax Ch. 9",
            relatedNotionIds = setOf("python.lists", "python.data_tools"),
            keywords = setOf(
                "liste", "list", "append", "extend", "sort", "sorted", "pop", "remove",
                "aliasing", "copie", "copy", "mutable", "comprehension", "compréhension",
                "index", "indexerror", "len"
            ),
            mentalModelFr = "Contrairement aux `str`, une `list` est mutable. Écrire `b = a` crée un alias : `a` et `b` pointent vers le MÊME objet en mémoire (`a is b` est `True`). Utilise `a.copy()` ou `a[:]` pour cloner.",
            keyConceptsFr = listOf(
                "`liste.sort()` et `liste.append(x)` modifient la liste sur place et retournent `None`. Utilise `sorted(liste)` pour obtenir une nouvelle liste triée.",
                "`append(x)` ajoute `x` comme un seul élément ; `extend(iterable)` fusionne ses éléments.",
                "Compréhension idiomatique : `carres_pairs = [n * n for n in nums if n % 2 == 0]` remplace boucle + `append`."
            ),
            canonicalExample = """
                original = [3, 1, 2]
                copie_triee = sorted(original)  # original reste [3, 1, 2]
                pairs = [n for n in copie_triee if n % 2 == 0]
            """.trimIndent(),
            commonPitfallsFr = listOf(
                "Écrire `t = t.sort()` ou `t = t.append(4)` : `t` devient `None` !",
                "Modifier une liste tout en itérant directement dessus (`for x in ma_liste: ma_liste.remove(x)` saute des éléments).",
                "Oublier que `b = a` partage les modifications entre `a` et `b`."
            ),
            socraticQuestionFr = "Si `a = [1, 2]` et `b = a`, que vaut `a` après `b.append(3)` ?"
        ),
        PythonKnowledgeEntry(
            id = "py_kb_dicts_tuples_sets",
            title = "Dictionnaires (.get, histogrammes), tuples, zip et sets",
            sources = "Think Python Ch. 11-12 • Python for Everybody Ch. 9-10 • OpenStax Ch. 8 & 10",
            relatedNotionIds = setOf("python.lists", "python.files_exceptions"),
            keywords = setOf(
                "dict", "dictionnaire", "cle", "clé", "valeur", "get", "keyerror", "items",
                "histogramme", "comptage", "tuple", "tuples", "unpacking", "deballage", "déballage",
                "zip", "enumerate", "set", "ensemble", "dsu", "counter", "hachage"
            ),
            mentalModelFr = "Un dictionnaire est une table de hachage reliant des clés immuables à des valeurs en temps moyen `O(1)`. Un tuple est une séquence immuable idéale pour grouper des valeurs hétérogènes ou servir de clé.",
            keyConceptsFr = listOf(
                "Idiome histogramme (PY4E) : `compteur[mot] = compteur.get(mot, 0) + 1` évite tout `KeyError`.",
                "Parcours propre : `for cle, val in d.items():` et `for idx, elem in enumerate(liste):`.",
                "Déballage de tuples et échange sans variable temporaire : `a, b = b, a` ; appariement via `zip(cles, vals)`.",
                "Un `set` (`{1, 2, 3}`) garantit l'unicité et le test `x in ensemble` en `O(1)`."
            ),
            canonicalExample = """
                mots = ["py", "code", "py", "ai"]
                freq = {}
                for mot in mots:
                    freq[mot] = freq.get(mot, 0) + 1
                top = sorted(((v, k) for k, v in freq.items()), reverse=True)
            """.trimIndent(),
            commonPitfallsFr = listOf(
                "Utiliser une liste comme clé de dictionnaire (`TypeError: unhashable type: 'list'`).",
                "Créer un tuple à un élément sans virgule : `(5)` est un `int`, `(5,)` est un tuple.",
                "Lire `d[cle]` sans vérifier `cle in d` ou sans `.get(cle, defaut)` (`KeyError`)."
            ),
            socraticQuestionFr = "Pourquoi une `list` ne peut-elle pas être clé d'un dictionnaire alors qu'un `tuple` d'entiers le peut ?"
        ),
        PythonKnowledgeEntry(
            id = "py_kb_files_exceptions",
            title = "Fichiers (with open) et gestion d'exceptions (try/except)",
            sources = "Think Python Ch. 14 • Python for Everybody Ch. 7 • OpenStax Ch. 8 & 13",
            relatedNotionIds = setOf("python.files_exceptions"),
            keywords = setOf(
                "fichier", "fichiers", "file", "open", "with", "read", "write", "csv",
                "exception", "exceptions", "try", "except", "finally", "raise",
                "valueerror", "filenotfounderror", "__main__"
            ),
            mentalModelFr = "Le gestionnaire de contexte `with open(...) as f:` garantit la fermeture du fichier même si une exception survient. `try / except` isole les opérations risquées (entrées utilisateur, disque, réseau).",
            keyConceptsFr = listOf(
                "Toujours préciser `encoding=\"utf-8\"` et utiliser `with open(...)`.",
                "Attraper des exceptions spécifiques (`ValueError`, `FileNotFoundError`), jamais un `except:` nu qui masque les bugs.",
                "Valider les préconditions métier avec `raise ValueError(\"message clair\")` et protéger les scripts avec `if __name__ == \"__main__\":`."
            ),
            canonicalExample = """
                try:
                    age = int(saisie)
                    if age < 0:
                        raise ValueError("L'âge doit être positif.")
                except ValueError as err:
                    print("Entrée invalide :", err)
            """.trimIndent(),
            commonPitfallsFr = listOf(
                "Oublier `f.close()` sans `with`, ou oublier `.rstrip()` en lisant les lignes (`\\n` résiduel).",
                "Utiliser `except:` sans type d'exception, ce qui cache les fautes de frappe (`NameError`)."
            ),
            socraticQuestionFr = "Quel avantage apporte `with open(...)` par rapport à `f = open(...); f.close()` en cas d'erreur ?"
        ),
        PythonKnowledgeEntry(
            id = "py_kb_oop_inheritance",
            title = "Classes, OOP, __init__, __str__, super() et Mixins",
            sources = "Think Python Ch. 15-18 • Python for Everybody Ch. 14 • OpenStax Ch. 11-12",
            relatedNotionIds = setOf("python.oop"),
            keywords = setOf(
                "classe", "class", "objet", "oop", "poo", "__init__", "__str__", "self",
                "methode", "méthode", "attribut", "heritage", "héritage", "super",
                "polymorphisme", "deepcopy", "mixin", "surcharge"
            ),
            mentalModelFr = "Une classe est un plan de fabrication ; une instance est un objet concret en mémoire. `self` représente toujours l'instance courante sur laquelle la méthode est appelée.",
            keyConceptsFr = listOf(
                "`__init__(self, ...)` initialise les attributs d'instance ; `__str__(self)` fournit une représentation lisible pour `print()`.",
                "`copy.copy()` réalise une copie superficielle ; `copy.deepcopy()` duplique aussi les objets imbriqués.",
                "En héritage (`class Enfant(Parent):`), appelle `super().__init__(...)` pour réutiliser l'initialisation parente sans duplication.",
                "Les classes Mixin ajoutent une capacité ciblée sans créer de hiérarchie en diamant complexe."
            ),
            canonicalExample = """
                class Compte:
                    def __init__(self, titulaire, solde=0):
                        self.titulaire = titulaire
                        self.solde = solde

                    def deposer(self, montant):
                        if montant <= 0:
                            raise ValueError("Montant positif requis")
                        self.solde += montant

                    def __str__(self):
                        return f"{self.titulaire} : {self.solde} €"
            """.trimIndent(),
            commonPitfallsFr = listOf(
                "Oublier `self` comme premier paramètre d'une méthode d'instance (`TypeError`).",
                "Déclarer une liste comme attribut de classe partagé au lieu de l'initialiser dans `__init__` via `self.items = []`."
            ),
            socraticQuestionFr = "Pourquoi initialise-t-on `self.elements = []` dans `__init__` plutôt qu'au niveau de la classe ?"
        ),
        PythonKnowledgeEntry(
            id = "py_kb_regex_json_sql",
            title = "Regex (re), JSON, Web/API et SQLite",
            sources = "Python for Everybody Ch. 11, 12, 13 & 15",
            relatedNotionIds = setOf("python.data_tools"),
            keywords = setOf(
                "regex", "regexp", "re", "findall", "search", "pattern", "json", "loads", "dumps",
                "api", "rest", "http", "urllib", "sqlite", "sqlite3", "sql", "join", "xml"
            ),
            mentalModelFr = "Les expressions régulières (`re`) extraient des motifs textuels avec précision ; `json` convertit entre texte JSON et `dict`/`list` Python ; `sqlite3` persiste des relations structurées via clés primaires et étrangères.",
            keyConceptsFr = listOf(
                "Utilise des raw strings `r'...'` en regex : `re.findall(r'\\d+', texte)`. `+?` et `*?` évitent la correspondance trop gourmande.",
                "Les parenthèses `(...)` dans `re.findall` ciblent uniquement la sous-partie utile à extraire.",
                "`json.loads(chaine)` désérialise du JSON en `dict`/`list` ; `json.dumps(obj, indent=2)` sérialise en JSON."
            ),
            canonicalExample = """
                import json, re
                brut = '{"emails": ["alice@dev.fr", "bob@py.org"]}'
                donnees = json.loads(brut)
                domaines = re.findall(r"@([\\w.-]+)", " ".join(donnees["emails"]))
            """.trimIndent(),
            commonPitfallsFr = listOf(
                "Oublier le préfixe `r` devant une regex contenant `\\d`, `\\s` ou `\\b`.",
                "Concaténer des entrées utilisateur dans une requête SQL au lieu d'utiliser des paramètres `?` (injection SQL)."
            ),
            socraticQuestionFr = "Quelle différence de résultat obtient-on entre `r'<.+>'` et `r'<.+?>'` sur `'<a>test</a>'` ?"
        ),
        PythonKnowledgeEntry(
            id = "py_kb_data_science_intro",
            title = "Fondations Data Science : NumPy, Pandas et Matplotlib",
            sources = "OpenStax Introduction to Python Programming Ch. 16",
            relatedNotionIds = setOf("python.data_tools"),
            keywords = setOf(
                "numpy", "pandas", "dataframe", "series", "ndarray", "loc", "iloc",
                "dropna", "fillna", "isnull", "matplotlib", "data", "vecteur", "csv"
            ),
            mentalModelFr = "NumPy remplace les boucles Python lentes par des opérations vectorisées sur des tableaux homogènes (`ndarray`). Pandas ajoute des étiquettes de lignes et colonnes (`DataFrame`) pour nettoyer et agréger des données tabulaires.",
            keyConceptsFr = listOf(
                "NumPy : `arr * 2` applique la multiplication à tous les éléments sans boucle `for`.",
                "Pandas : `.loc[etiquette]` indexe par nom (borne incluse) alors que `.iloc[position]` indexe par entier (borne exclue).",
                "Nettoyage : `df.isnull().sum()`, `df.dropna()` ou `df.fillna(valeur)` traitent les valeurs manquantes."
            ),
            canonicalExample = """
                import pandas as pd
                df = pd.DataFrame({"nom": ["Léo", "Amina"], "note": [14, 18]})
                admis = df[df["note"] >= 15]
            """.trimIndent(),
            commonPitfallsFr = listOf(
                "Confondre `.loc` (par étiquette) et `.iloc` (par indice positionnel).",
                "Utiliser `and` au lieu de `&` avec des parenthèses lors du filtrage booléen Pandas (`df[(a) & (b)]`)."
            ),
            socraticQuestionFr = "Dans Pandas, quelle est la différence clé entre `df.loc[0:2]` et `df.iloc[0:2]` ?"
        ),
        PythonKnowledgeEntry(
            id = "py_kb_debugging_method",
            title = "Stratégie de débogage et classification des erreurs",
            sources = "Think Python Ch. 1 & Annexe A • Python for Everybody Ch. 1 • OpenStax Ch. 1",
            relatedNotionIds = emptySet(),
            keywords = setOf(
                "bug", "debug", "debogage", "débogage", "erreur", "syntaxerror", "indentationerror",
                "typeerror", "nameerror", "indexerror", "traceback", "comprends pas", "bloqué", "aide"
            ),
            mentalModelFr = "Le débogage est une démarche expérimentale : on classe l'erreur (syntaxe, exécution ou sémantique), on localise par bissection (à mi-chemin dans le code) et on formule une hypothèse testable.",
            keyConceptsFr = listOf(
                "1) Erreur de syntaxe (`SyntaxError`, `IndentationError`) : Python refuse même de démarrer.",
                "2) Erreur d'exécution (Exception : `NameError`, `TypeError`, `KeyError`, `IndexError`) : le traceback pointe la ligne exacte.",
                "3) Erreur sémantique : le programme tourne sans planter mais produit un mauvais résultat.",
                "Méthode 4R : Reading (relire), Running (tester avec des prints ciblés), Ruminating (réfléchir), Rubberducking (expliquer à voix haute), Retreating (revenir à la dernière version qui fonctionnait)."
            ),
            canonicalExample = """
                # Échafaudage (scaffolding) par print ciblé puis retrait une fois vérifié
                def moyenne(notes):
                    # print("DEBUG notes =", notes, type(notes))
                    return sum(notes) / len(notes)
            """.trimIndent(),
            commonPitfallsFr = listOf(
                "Modifier 5 lignes à la fois sans re-tester après chaque changement.",
                "Ignorer la dernière ligne du traceback qui donne pourtant le type exact d'exception et la cause."
            ),
            socraticQuestionFr = "D'après le message d'erreur, s'agit-il d'une erreur de syntaxe, d'exécution ou de logique ?"
        )
    )

    fun retrieveForPrompt(
        query: String,
        notionId: String? = null,
        recentErrors: List<ErrorPatternRecord> = emptyList(),
        maxResults: Int = 2
    ): List<PythonKnowledgeEntry> {
        val normalizedQuery = normalizeText(query)
        val queryTokens = normalizedQuery.split(Regex("[^a-z0-9_+#]+")).filter { it.length >= 2 }.toSet()
        val activeErrorText = recentErrors.filter { !it.resolved }
            .joinToString(" ") { "${it.errorType} ${it.description} ${it.notionId}" }
            .let(::normalizeText)

        val scored = entries.map { entry ->
            var score = 0
            if (notionId != null && notionId in entry.relatedNotionIds) {
                score += 10
            }
            for (kw in entry.keywords) {
                val nkw = normalizeText(kw)
                if (nkw in queryTokens) {
                    score += 6
                } else if (nkw.length >= 4 && normalizedQuery.contains(nkw)) {
                    score += 4
                }
                if (activeErrorText.isNotEmpty() && activeErrorText.contains(nkw)) {
                    score += 3
                }
            }
            if (notionId != null && recentErrors.any { !it.resolved && it.notionId in entry.relatedNotionIds }) {
                score += 2
            }
            entry to score
        }

        val matches = scored.filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(maxResults)
            .map { it.first }

        return if (matches.isNotEmpty()) {
            matches
        } else {
            // Par défaut, fournit la fiche variables/types et la méthode de débogage si contexte Python général
            listOf(entries.first(), entries.last())
        }
    }

    fun formatContextForGemini(
        query: String,
        notionId: String? = null,
        recentErrors: List<ErrorPatternRecord> = emptyList()
    ): String {
        val selected = retrieveForPrompt(query = query, notionId = notionId, recentErrors = recentErrors, maxResults = 2)
        return buildString {
            appendLine(corePedagogyCharter)
            appendLine()
            appendLine("EXTRAITS PÉDAGOGIQUES CIBLÉS DES MANUELS :")
            selected.forEach { entry ->
                appendLine("### ${entry.title} (${entry.sources})")
                appendLine("- Modèle mental : ${entry.mentalModelFr}")
                appendLine("- Règles clés : ${entry.keyConceptsFr.joinToString(" | ")}")
                appendLine("- Pièges à prévenir : ${entry.commonPitfallsFr.joinToString(" | ")}")
                appendLine("- Exemple canonique :\n```python\n${entry.canonicalExample}\n```")
                appendLine("- Question socratique suggérée : ${entry.socraticQuestionFr}")
            }
        }.trim()
    }

    fun formatOfflineTutorExplanation(
        query: String,
        notionId: String? = null,
        recentErrors: List<ErrorPatternRecord> = emptyList()
    ): String {
        val top = retrieveForPrompt(query = query, notionId = notionId, recentErrors = recentErrors, maxResults = 1).first()
        return buildString {
            appendLine("**${top.title}** _(${top.sources})_")
            appendLine()
            appendLine("**Modèle mental :** ${top.mentalModelFr}")
            appendLine()
            appendLine("**Points essentiels :**")
            top.keyConceptsFr.forEach { appendLine("• $it") }
            appendLine()
            appendLine("**Exemple idiomatique :**")
            appendLine("```python")
            appendLine(top.canonicalExample)
            appendLine("```")
            appendLine()
            appendLine("**Piège fréquent :** ${top.commonPitfallsFr.first()}")
            appendLine()
            appendLine("**Pour vérifier :** ${top.socraticQuestionFr}")
        }.trim()
    }

    private fun normalizeText(raw: String): String =
        raw.lowercase()
            .replace('é', 'e')
            .replace('è', 'e')
            .replace('ê', 'e')
            .replace('à', 'a')
            .replace('â', 'a')
            .replace('î', 'i')
            .replace('ô', 'o')
            .replace('û', 'u')
            .replace('ù', 'u')
            .replace('ç', 'c')
}
