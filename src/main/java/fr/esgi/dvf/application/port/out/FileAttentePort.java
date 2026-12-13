package fr.esgi.dvf.application.port.out;

public interface FileAttentePort {

    /**
     * Ajoute une tâche à la file commune : les tâches s'exécutent
     * une par une, dans l'ordre d'arrivée.
     */
    void ajouter(Runnable tache);
}
