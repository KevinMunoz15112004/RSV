package servidor;

/**
 * Representa una reserva simple mantenida por el servidor.
 */
public class Reservation {
    private final int id;
    private final String name;
    private final String date;
    private final String time;
    private final int people;

    public Reservation(int id, String name, String date, String time, int people) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.time = time;
        this.people = people;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public int getPeople() { return people; }

    @Override
    public String toString() {
        return String.format("Reservation[id=%d,name=%s,date=%s,time=%s,people=%d]",
                id, name, date, time, people);
    }
}

