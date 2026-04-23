package kalume.tictactoe.api.repository;

import kalume.tictactoe.api.entity.MatchEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface JpaMatchRepository extends JpaRepository<MatchEntity, UUID> {
}
