package org.hibernate.orm.test.mapping.formula;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.hibernate.annotations.Formula;
import org.hibernate.testing.orm.junit.DomainModel;
import org.hibernate.testing.orm.junit.Jira;
import org.hibernate.testing.orm.junit.SessionFactory;
import org.hibernate.testing.orm.junit.SessionFactoryScope;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DomainModel(annotatedClasses = FormulaOrderByTest.Item.class)
@SessionFactory
class FormulaOrderByTest {
	@BeforeAll
	void setUp(SessionFactoryScope scope) {
		scope.inTransaction( session -> {
			session.persist( new Item( 1, 10 ) );
			session.persist( new Item( 2, 20 ) );
		} );
	}

	@AfterAll
	void tearDown(SessionFactoryScope scope) {
		scope.dropData();
	}

	@Test
	@Jira("https://hibernate.atlassian.net/browse/HHH-21246")
	void orderByFormulaSharingAColumnName(SessionFactoryScope scope) {
		scope.inTransaction( session -> {
			var items = session.createSelectionQuery( "from Item i order by i.score", Item.class ).getResultList();
			assertEquals( List.of( 2, 1 ), items.stream().map( item -> item.id ).toList() );
			assertEquals( List.of( -20, -10 ), items.stream().map( item -> item.score ).toList() );
		} );
	}

	@Entity(name = "Item")
	static class Item {
		@Id
		int id;

		@Column(name = "score")
		int rawScore;

		@Formula("-score")
		int score;

		Item() {
		}

		Item(int id, int rawScore) {
			this.id = id;
			this.rawScore = rawScore;
		}
	}
}
