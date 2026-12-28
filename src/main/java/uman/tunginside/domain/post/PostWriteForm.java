package uman.tunginside.domain.post;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostWriteForm {
    @NotBlank @Length(max = 20, message = "줄임말은 최대 길이가 {max}입니다")
    private String abbr;
    @NotBlank @Length(max = 255, message = "제목은 최대 길이가 {max}입니다")
    private String title;
    @NotBlank @Length(max = 1000, message = "내용은 최대 길이가 {max}입니다")
    private String content;
    @Length(max = 20, message = "패스워드는 최대 길이가 {max}입니다")
    private String password;
    @Length(max = 262_144, message = "본문 서식 데이터가 너무 큽니다")
    private String richContent;

    public PostWriteForm(String abbr, String title, String content, String password) {
        this(abbr, title, content, password, null);
    }
}
