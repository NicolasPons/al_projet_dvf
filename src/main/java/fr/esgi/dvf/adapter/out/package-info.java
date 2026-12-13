/**
 * Adaptateurs sortants : ils implémentent un port.out avec une technologie précise.
 * <ul>
 *   <li>csv : lecture du fichier DVF</li>
 *   <li>persistence : entités JPA et repositories H2</li>
 *   <li>queue : file d'attente en mémoire (un seul thread)</li>
 *   <li>pdf : génération du PDF</li>
 *   <li>storage : stockage des PDF dans MinIO</li>
 *   <li>memory : conservation des demandes de PDF</li>
 * </ul>
 */
package fr.esgi.dvf.adapter.out;
