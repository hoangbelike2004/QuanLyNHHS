package com.QuanLyNHHS;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import com.QuanLyNHHS.support.MenuTestApplication;

@SpringBootTest(classes = MenuTestApplication.class)
@ActiveProfiles("test")
class QuanLyNhhsApplicationTests {

	@Test
	void contextLoads() {
	}

}
