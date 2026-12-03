package tyler.gymmatch.gymmatch.messaging;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ChatMessageRepo
    extends JpaRepository<ChatMessage, String>, JpaSpecificationExecutor<ChatMessage> {}
