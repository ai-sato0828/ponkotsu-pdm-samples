package lab;

import org.springframework.beans.BeanUtils;

public class CustomerChanges {
    // 再現用。表示名以外も上書きする。
    public void copyAll(CustomerEdit dto, Customer current) {
        BeanUtils.copyProperties(dto, current);
    }

    // 連絡先だけを除外した場合の比較用。
    public void skipContact(CustomerEdit dto, Customer current) {
        BeanUtils.copyProperties(dto, current, "contact");
    }

    public void rename(CustomerEdit dto, Customer current) {
        String name = dto.getDisplayName();
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("displayName is required");
        }
        current.setDisplayName(name);
    }

    public void removeContact(Customer current) {
        current.setContact(null);
    }
}
