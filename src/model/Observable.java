package model;
import java.util.ArrayList;

public abstract class Observable {
    private ArrayList<Observer> observers;

    public Observable() {
        this.observers = new ArrayList<>();
    }

    /**
     * Ajoute un nouvel observateur à la liste.
     * @param o L'observateur à ajouter
     */
    public void addObserver(Observer o) {
        this.observers.add(o);
    }

    /**
     * Prévient tous les observateurs de la liste qu'un changement a eu lieu.
     * On fait appel à la méthode update() pour chaque Observer.
     */
    public void notifyObservers() {
        for(Observer o : observers) {
            o.update();
        }
    }
}
