/**
 * Adaptateurs entrants : ils reçoivent une demande de l'extérieur et appellent un port.in.
 * <ul>
 *   <li>scheduler : import des biens toutes les 5 minutes</li>
 *   <li>rest : API REST en lecture seule (GET /api/biens) et son DTO BienResponse</li>
 *   <li>web : formulaire Thymeleaf et suivi des demandes de PDF</li>
 * </ul>
 */
package fr.esgi.dvf.adapter.in;
