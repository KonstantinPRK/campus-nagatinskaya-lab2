package ru.synergy.campus;

/** Граница доступа к данным кампуса. */
public interface CampusRepository {
    CampusGraph getGraph();
}
