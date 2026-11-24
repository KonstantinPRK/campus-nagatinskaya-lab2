package ru.synergy.campus;

/** Учебное хранилище карты в оперативной памяти. */
public final class InMemoryCampusRepository implements CampusRepository {
    private final CampusGraph graph;

    public InMemoryCampusRepository(CampusGraph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Граф кампуса не задан");
        }
        this.graph = graph;
    }

    public static InMemoryCampusRepository createNagatinskayaDemo() {
        return new InMemoryCampusRepository(CampusGraph.createNagatinskayaDemo());
    }

    @Override
    public CampusGraph getGraph() {
        return graph;
    }
}
