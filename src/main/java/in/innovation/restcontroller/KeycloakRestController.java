package in.innovation.restcontroller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class KeycloakRestController {
	
	@GetMapping("/admin")
	public String getAdminDetails() {
		return "Hello Admin..!";
	}
	
	@GetMapping("/user")
	public String getUserDetails() {
		return "Hello User...!";
	}

}
