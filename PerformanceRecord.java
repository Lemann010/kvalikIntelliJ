package main.java.com.example;

public class PerformanceRecord {
    private int id;
    private int numberN;
    private double timeSec;
    private long resultNumber;

    public PerformanceRecord(int id, int numberN, double timeSec, long resultNumber) {
        this.id = id;
        this.numberN = numberN;
        this.timeSec = timeSec;
        this.resultNumber = resultNumber;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getNumberN() { return numberN; }
    public void setNumberN(int numberN) { this.numberN = numberN; }

    public double getTimeSec() { return timeSec; }
    public void setTimeSec(double timeSec) { this.timeSec = timeSec; }

    public long getResultNumber() { return resultNumber; }
    public void setResultNumber(long resultNumber) { this.resultNumber = resultNumber; }
}