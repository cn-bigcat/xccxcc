package io.hehe.modules.sys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 修改密码
 *
 * @author xiaoc
 * @since 1.0.0
 */
@Data
@Schema(title = "修改密码")
public class PasswordDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "原密码")
    @NotBlank(message="{sysuser.password.require}")
    private String password;

    @Schema(title = "新密码")
    @NotBlank(message="{sysuser.password.require}")
    private String newPassword;

}
