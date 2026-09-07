package uman.tunginside.domain.member;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class MemberSignupForm {
    @NotBlank @Length(min=4, max = 20, message = "아이디 길이가 {min}이상 {max}이하여야 합니다")
    @Pattern(regexp = "^[a-zA-Z0-9]+$",
            message = "아이디는 영문, 숫자만 가능합니다.")
    private String userid;
    @NotBlank @Length(min=4, max = 20, message = "비밀번호 길이가 {min}이상 {max}이하여야 합니다")
    @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*[0-9])[a-zA-Z0-9]+$",
            message = "비밀번호는 영문, 숫자만 가능합니다. 영문자와 숫자 각각 1개씩은 꼭 포함해야 합니다.")
    private String password;
    @NotBlank @Length(max = 20)
    private String nickname;
}
