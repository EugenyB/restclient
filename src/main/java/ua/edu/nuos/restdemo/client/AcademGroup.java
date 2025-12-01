package ua.edu.nuos.restdemo.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AcademGroup {
    private int id;
    private String name;
    private String major;
}
