package edu.eci.arsw.blueprints.persistence.impl.jpa;

import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "blueprints",
       uniqueConstraints = @UniqueConstraint(columnNames = {"author", "name"}))
public class BlueprintJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false)
    private String name;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "blueprint_points",
                     joinColumns = @JoinColumn(name = "blueprint_id"))
    @OrderColumn(name = "point_order")
    private List<PointEmbeddable> points = new ArrayList<>();

    protected BlueprintJpaEntity() {}

    public BlueprintJpaEntity(String author, String name, List<Point> pts) {
        this.author = author;
        this.name = name;
        if (pts != null) pts.forEach(p -> this.points.add(new PointEmbeddable(p.x(), p.y())));
    }

    public String getAuthor() { return author; }
    public String getName()   { return name; }
    public List<PointEmbeddable> getPoints() { return points; }

    public Blueprint toDomain() {
        List<Point> pts = points.stream().map(p -> new Point(p.getX(), p.getY())).toList();
        return new Blueprint(author, name, pts);
    }

    public static BlueprintJpaEntity fromDomain(Blueprint bp) {
        return new BlueprintJpaEntity(bp.getAuthor(), bp.getName(), bp.getPoints());
    }
}
