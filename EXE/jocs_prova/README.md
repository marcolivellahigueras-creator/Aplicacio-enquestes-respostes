# Jocs de Proves - Sistema d'Anàlisi d'Enquestes

Aquest directori conté els fitxers CSV per als jocs de proves del sistema.

## Llistat de Jocs de Proves

| ID | Nom | Fitxers | Descripció |
|----|-----|---------|------------|
| JP01 | Funcionalitat Bàsica | `JP01_enquesta_basica.csv`, `JP01_respostes_basica.csv` | Prova flux normal CRUD |
| JP02 | Valors Frontera | `JP02_enquesta_valors_frontera.csv`, `JP02_respostes_frontera.csv` | Límits numèrics |
| JP03 | Selecció Múltiple | `JP03_enquesta_seleccio_multiple.csv`, `JP03_respostes_seleccio_multiple.csv` | Preguntes múltiples |
| JP04 | Clustering 2 Grups | `JP04_enquesta_clustering_2grups.csv`, `JP04_respostes_clustering_2grups.csv` | 2 clusters clars |
| JP05 | Clustering 3 Grups | `JP05_enquesta_clustering_3grups.csv`, `JP05_respostes_clustering_3grups.csv` | Mètode del colze |
| JP06 | Respostes Idèntiques | `JP06_enquesta_identiques.csv`, `JP06_respostes_identiques.csv` | Cas degeneratiu |
| JP07 | Única Resposta | `JP07_enquesta_unica_resposta.csv`, `JP07_respostes_unica.csv` | Mínim absolut |
| JP08 | Gran Volum | `JP08_enquesta_gran_volum.csv` | Rendiment (usar respostes_raco.csv) |
| JP09 | Text Extens | `JP09_enquesta_text_extens.csv`, `JP09_respostes_text.csv` | Caràcters especials |
| JP10 | Pesos | `JP10_enquesta_pesos.csv`, `JP10_respostes_pesos.csv` | Impacte dels pesos |
| JP11 | Enquesta Buida | `JP11_enquesta_buida.csv` | Error: sense respostes |
| JP12 | CSV Malformat | `JP12_enquesta_malformada.csv` | Error: format invàlid |
| JP13 | Enquesta Mixta | `JP13_enquesta_mixta.csv`, `JP13_respostes_mixta.csv` | Tots els tipus |
| JP14 | K-means++ | `JP14_enquesta_kmeanspp.csv`, `JP14_respostes_kmeanspp.csv` | Comparació variants |

## Ús

Per executar un joc de proves:

1. Iniciar l'aplicació: `java -jar gui-aplicacio.jar`
2. Importar l'enquesta: Enquestes → Importar → Seleccionar fitxer enquesta
3. Importar respostes: Respostes → Importar → Seleccionar fitxer respostes
4. Executar clustering: Anàlisi → Seleccionar enquesta → Configurar K → Executar

## Format dels Fitxers

### Enquestes
```
ID_ENQUESTA;TITOL;DESCRIPCIO;ID_PREGUNTA;TIPUS;ENUNCIAT;OBLIGATORIA;PARAMS...;PES
```

### Respostes
```
ID_ENQUESTA;ID_RESPOSTA;ID_PREGUNTA;TIPUS_RESPOSTA;VALOR
```
