package com.apna.pgapp.models;

/**
 * Pairs a Room with its computed recommendation score.
 */
public class PropertyScore implements Comparable<PropertyScore> {
    private Room room;
    private double score;

    public PropertyScore() {}

    public PropertyScore(Room room, double score) {
        this.room = room;
        this.score = score;
    }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    @Override
    public int compareTo(PropertyScore other) {
        // Descending order (highest score first)
        return Double.compare(other.score, this.score);
    }
}
