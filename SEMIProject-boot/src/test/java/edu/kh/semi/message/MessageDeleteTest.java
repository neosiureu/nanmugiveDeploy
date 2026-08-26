package edu.kh.semi.message;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.kh.semi.message.model.dto.Message;
import edu.kh.semi.message.model.mapper.MessageMapper;

@SpringBootTest
@Transactional   // 테스트 후 롤백 - 실제 DB에 흔적을 남기지 않는다
@DisplayName("쪽지 삭제 플래그 분리 검증")
class MessageDeleteTest {

    @Autowired
    private MessageMapper mapper;

    private static final int SENDER = 7;    // tester1의 정보
    private static final int RECEIVER = 8;  // tester2의 정보
    private static final int BOARD_NO = 49; // 실제 있는 boardNo

    /** 테스트용 쪽지 하나를 만들고 messageNo를 돌려준다 */
    private int 쪽지_하나_보내기() {
        Message m = new Message();
        m.setMessageText("테스트 쪽지");
        m.setSenderNo(SENDER);
        m.setReceiverNo(RECEIVER);
        m.setBoardNo(BOARD_NO);
        mapper.insertMessage(m);
        return m.getMessageNo();  // selectKey로 채워진다
    }

    @Test
    @DisplayName("보낸 사람이 지워도 받은 사람 쪽지함에는 남는다")
    void 발신자_삭제시_수신자_쪽지_유지() {
        // given - 쪽지 하나를 보내고, 양쪽 개수를 기록해둔다
        int messageNo = 쪽지_하나_보내기();
        int 보낸함_before = mapper.getSentCount(SENDER);
        int 받은함_before = mapper.getReceivedCount(RECEIVER);

        // when - 보낸 쪽에서만 삭제
        Message target = new Message();
        target.setMessageNo(messageNo);
        mapper.deleteMessagePageOut(target);

        // then - 보낸함은 줄고, 받은함은 그대로여야 한다
        assertEquals(보낸함_before - 1, mapper.getSentCount(SENDER),
                "보낸 쪽에서 지웠으므로 보낸쪽지함에서는 사라져야 한다");
        assertEquals(받은함_before, mapper.getReceivedCount(RECEIVER),
                "받은 사람은 지운 적이 없으므로 받은쪽지함에 그대로 남아야 한다");
    }

    @Test
    @DisplayName("받은 사람이 지워도 보낸 사람 쪽지함에는 남는다")
    void 수신자_삭제시_발신자_쪽지_유지() {
        // given
        int messageNo = 쪽지_하나_보내기();
        int 보낸함_before = mapper.getSentCount(SENDER);
        int 받은함_before = mapper.getReceivedCount(RECEIVER);

        // when - 받은 쪽에서만 삭제
        Message target = new Message();
        target.setMessageNo(messageNo);
        mapper.deleteMessagePageIn(target);

        // then
        assertEquals(받은함_before - 1, mapper.getReceivedCount(RECEIVER));
        assertEquals(보낸함_before, mapper.getSentCount(SENDER),
                "보낸 사람은 지운 적이 없으므로 보낸쪽지함에 그대로 남아야 한다");
    }

    @Test
    @DisplayName("양쪽 모두 지우면 어느 쪽에서도 조회되지 않는다")
    void 양쪽_삭제시_모두_제외() {
        // given
        int messageNo = 쪽지_하나_보내기();
        int 보낸함_before = mapper.getSentCount(SENDER);
        int 받은함_before = mapper.getReceivedCount(RECEIVER);

        // when
        Message target = new Message();
        target.setMessageNo(messageNo);
        mapper.deleteMessagePageOut(target);
        mapper.deleteMessagePageIn(target);

        // then
        assertEquals(보낸함_before - 1, mapper.getSentCount(SENDER));
        assertEquals(받은함_before - 1, mapper.getReceivedCount(RECEIVER));
    }
}
