package com.example.data.questions

import com.example.data.model.MathQuestion
import com.example.data.model.MathTopic

internal val questionBankPart2: List<MathQuestion> = listOf(
    // ===== TỔ HỢP & XÁC SUẤT (8 câu) =====
    MathQuestion(
        id = "th_1", topic = MathTopic.TO_HOP, grade = 10, difficulty = 1,
        prompt = "Số cách xếp 4 học sinh thành một hàng ngang là:",
        options = listOf("24", "16", "12", "4"),
        correctIndex = 0,
        solution = "Mỗi cách xếp là một hoán vị của 4 phần tử: \\sub{P}{4} = 4! = 24."
    ),
    MathQuestion(
        id = "th_2", topic = MathTopic.TO_HOP, grade = 10, difficulty = 1,
        prompt = "Giá trị của tổ hợp \\subsup{C}{5}{2} bằng:",
        options = listOf("10", "20", "25", "15"),
        correctIndex = 0,
        solution = "\\subsup{C}{5}{2} = \\frac{5!}{2!⋅3!} = \\frac{5⋅4}{2} = 10."
    ),
    MathQuestion(
        id = "th_3", topic = MathTopic.TO_HOP, grade = 10, difficulty = 1,
        prompt = "Gieo một con xúc xắc cân đối một lần. Xác suất để xuất hiện mặt chẵn chấm là:",
        options = listOf("\\frac{1}{2}", "\\frac{1}{3}", "\\frac{2}{3}", "\\frac{1}{6}"),
        correctIndex = 0,
        solution = "Không gian mẫu có 6 phần tử. Các mặt chẵn là {2, 4, 6} ⇒ P = \\frac{3}{6} = \\frac{1}{2}."
    ),
    MathQuestion(
        id = "th_4", topic = MathTopic.TO_HOP, grade = 10, difficulty = 2,
        prompt = "Trong khai triển \\sup{(x + 2)}{4}, hệ số của \\sup{x}{3} bằng:",
        options = listOf("8", "4", "16", "12"),
        correctIndex = 0,
        solution = "Số hạng chứa \\sup{x}{3} là \\subsup{C}{4}{1} ⋅ \\sup{x}{3} ⋅ \\sup{2}{1} = 4⋅2⋅\\sup{x}{3} = 8\\sup{x}{3}. Hệ số bằng 8."
    ),
    MathQuestion(
        id = "th_5", topic = MathTopic.TO_HOP, grade = 11, difficulty = 2,
        prompt = "Hai biến cố A và B độc lập có P(A) = 0,4 và P(B) = 0,5. Khi đó P(A ∩ B) bằng:",
        options = listOf("0,2", "0,9", "0,45", "0,1"),
        correctIndex = 0,
        solution = "Vì A và B độc lập nên P(A ∩ B) = P(A)⋅P(B) = 0,4 ⋅ 0,5 = 0,2."
    ),
    MathQuestion(
        id = "th_6", topic = MathTopic.TO_HOP, grade = 12, difficulty = 2,
        prompt = "Biết P(A) = 0,5 và P(A ∩ B) = 0,3. Xác suất có điều kiện P(B | A) bằng:",
        options = listOf("0,6", "0,15", "0,8", "0,4"),
        correctIndex = 0,
        solution = "P(B | A) = \\frac{P(A ∩ B)}{P(A)} = \\frac{0,3}{0,5} = 0,6."
    ),
    MathQuestion(
        id = "th_7", topic = MathTopic.TO_HOP, grade = 10, difficulty = 2,
        prompt = "Từ các chữ số 1, 2, 3, 4 lập được bao nhiêu số tự nhiên có 2 chữ số khác nhau?",
        options = listOf("12", "16", "6", "24"),
        correctIndex = 0,
        solution = "Số chỉnh hợp chập 2 của 4 phần tử: \\subsup{A}{4}{2} = 4⋅3 = 12."
    ),
    MathQuestion(
        id = "th_8", topic = MathTopic.TO_HOP, grade = 10, difficulty = 3,
        prompt = "Hộp có 3 bi đỏ và 2 bi xanh. Lấy ngẫu nhiên 2 bi. Xác suất lấy được 2 bi đỏ là:",
        options = listOf("\\frac{3}{10}", "\\frac{1}{5}", "\\frac{2}{5}", "\\frac{3}{5}"),
        correctIndex = 0,
        solution = "n(Ω) = \\subsup{C}{5}{2} = 10. Số cách lấy 2 bi đỏ là \\subsup{C}{3}{2} = 3 ⇒ P = \\frac{3}{10}."
    ),

    // ===== HÌNH HỌC KHÔNG GIAN (8 câu) =====
    MathQuestion(
        id = "kg_1", topic = MathTopic.HINH_KG, grade = 11, difficulty = 1,
        prompt = "Thể tích của khối chóp có diện tích đáy B = 9 và chiều cao h = 4 bằng:",
        options = listOf("12", "36", "18", "13"),
        correctIndex = 0,
        solution = "V = \\frac{1}{3}⋅B⋅h = \\frac{1}{3}⋅9⋅4 = 12."
    ),
    MathQuestion(
        id = "kg_2", topic = MathTopic.HINH_KG, grade = 11, difficulty = 1,
        prompt = "Thể tích của khối lập phương có cạnh bằng 3 là:",
        options = listOf("27", "9", "54", "18"),
        correctIndex = 0,
        solution = "V = \\sup{a}{3} = \\sup{3}{3} = 27."
    ),
    MathQuestion(
        id = "kg_3", topic = MathTopic.HINH_KG, grade = 11, difficulty = 1,
        prompt = "Một hình trụ có bán kính đáy r = 2 và chiều cao h = 5. Thể tích khối trụ là:",
        options = listOf("20π", "10π", "25π", "40π"),
        correctIndex = 0,
        solution = "V = π\\sup{r}{2}h = π⋅\\sup{2}{2}⋅5 = 20π."
    ),
    MathQuestion(
        id = "kg_4", topic = MathTopic.HINH_KG, grade = 12, difficulty = 2,
        prompt = "Hình nón có bán kính đáy r = 3 và chiều cao h = 4. Độ dài đường sinh l bằng:",
        options = listOf("5", "7", "\\sqrt{7}", "6"),
        correctIndex = 0,
        solution = "l = \\sqrt{r² + h²} = \\sqrt{3² + 4²} = \\sqrt{25} = 5."
    ),
    MathQuestion(
        id = "kg_5", topic = MathTopic.HINH_KG, grade = 12, difficulty = 2,
        prompt = "Diện tích mặt cầu có bán kính R = 2 bằng:",
        options = listOf("16π", "8π", "36π", "12π"),
        correctIndex = 0,
        solution = "S = 4π\\sup{R}{2} = 4π⋅\\sup{2}{2} = 16π."
    ),
    MathQuestion(
        id = "kg_6", topic = MathTopic.HINH_KG, grade = 11, difficulty = 2,
        prompt = "Cho hình chóp S.ABCD có SA ⊥ (ABCD), đáy hình vuông cạnh a và SA = a\\sqrt{6}. Góc giữa SC và (ABCD) bằng:",
        options = listOf("60°", "30°", "45°", "90°"),
        correctIndex = 0,
        solution = "Hình chiếu của SC lên (ABCD) là AC = a\\sqrt{2}. Do đó tan(∠SCA) = \\frac{a√6}{a√2} = \\sqrt{3} ⇒ ∠SCA = 60°."
    ),
    MathQuestion(
        id = "kg_7", topic = MathTopic.HINH_KG, grade = 12, difficulty = 2,
        prompt = "Thể tích của khối cầu có bán kính R = 3 bằng:",
        options = listOf("36π", "27π", "108π", "12π"),
        correctIndex = 0,
        solution = "V = \\frac{4}{3}π\\sup{R}{3} = \\frac{4}{3}π⋅27 = 36π."
    ),
    MathQuestion(
        id = "kg_8", topic = MathTopic.HINH_KG, grade = 11, difficulty = 3,
        prompt = "Cho lăng trụ đứng có đáy là tam giác vuông cạnh góc vuông 3 và 4, chiều cao h = 6. Thể tích là:",
        options = listOf("36", "72", "12", "18"),
        correctIndex = 0,
        solution = "Diện tích đáy B = \\frac{1}{2}⋅3⋅4 = 6. Thể tích V = B⋅h = 6⋅6 = 36."
    ),

    // ===== TỌA ĐỘ OXY & OXYZ (8 câu) =====
    MathQuestion(
        id = "ox_1", topic = MathTopic.OXYZ, grade = 12, difficulty = 1,
        prompt = "Trong Oxyz, vectơ pháp tuyến của mặt phẳng (P): 2x − y + 3z − 5 = 0 là:",
        options = listOf("\\vec{n} = (2; −1; 3)", "\\vec{n} = (2; 1; 3)", "\\vec{n} = (2; −1; −5)", "\\vec{n} = (−1; 3; −5)"),
        correctIndex = 0,
        solution = "Mặt phẳng Ax + By + Cz + D = 0 có một VTPT là \\vec{n} = (A; B; C) = (2; −1; 3)."
    ),
    MathQuestion(
        id = "ox_2", topic = MathTopic.OXYZ, grade = 12, difficulty = 1,
        prompt = "Trong không gian Oxyz, độ dài vectơ \\vec{u} = (1; −2; 2) bằng:",
        options = listOf("3", "5", "\\sqrt{5}", "1"),
        correctIndex = 0,
        solution = "|\\vec{u}| = \\sqrt{1² + (−2)² + 2²} = \\sqrt{1 + 4 + 4} = \\sqrt{9} = 3."
    ),
    MathQuestion(
        id = "ox_3", topic = MathTopic.OXYZ, grade = 10, difficulty = 1,
        prompt = "Trong mặt phẳng Oxy, cho A(1; 3) và B(5; −1). Tọa độ trung điểm M của AB là:",
        options = listOf("M(3; 1)", "M(2; −2)", "M(6; 2)", "M(4; −4)"),
        correctIndex = 0,
        solution = "M(\\frac{1 + 5}{2}; \\frac{3 + (−1)}{2}) = M(3; 1)."
    ),
    MathQuestion(
        id = "ox_4", topic = MathTopic.OXYZ, grade = 12, difficulty = 2,
        prompt = "Tích vô hướng của hai vectơ \\vec{a} = (2; −1; 3) và \\vec{b} = (1; 4; 2) bằng:",
        options = listOf("4", "6", "12", "2"),
        correctIndex = 0,
        solution = "\\vec{a} ⋅ \\vec{b} = 2⋅1 + (−1)⋅4 + 3⋅2 = 2 − 4 + 6 = 4."
    ),
    MathQuestion(
        id = "ox_5", topic = MathTopic.OXYZ, grade = 12, difficulty = 2,
        prompt = "Mặt cầu (S): \\sup{(x − 1)}{2} + \\sup{(y + 2)}{2} + \\sup{z}{2} = 16 có tâm I và bán kính R là:",
        options = listOf("I(1; −2; 0), R = 4", "I(−1; 2; 0), R = 4", "I(1; −2; 0), R = 16", "I(1; 2; 0), R = 4"),
        correctIndex = 0,
        solution = "Phương trình \\sup{(x − a)}{2} + \\sup{(y − b)}{2} + \\sup{(z − c)}{2} = \\sup{R}{2} ⇒ I(1; −2; 0), R = \\sqrt{16} = 4."
    ),
    MathQuestion(
        id = "ox_6", topic = MathTopic.OXYZ, grade = 12, difficulty = 2,
        prompt = "Khoảng cách từ điểm M(0; 0; 2) đến mặt phẳng (P): 2x + 2y + z − 5 = 0 là:",
        options = listOf("1", "3", "\\frac{5}{3}", "2"),
        correctIndex = 0,
        solution = "d(M, (P)) = \\frac{|0 + 0 + 2 − 5|}{√(4 + 4 + 1)} = \\frac{3}{3} = 1."
    ),
    MathQuestion(
        id = "ox_7", topic = MathTopic.OXYZ, grade = 10, difficulty = 2,
        prompt = "Trong mặt phẳng Oxy, đường thẳng d có phương trình tham số x = 1 + 3t; y = −2 − 4t. Độ dài vectơ chỉ phương \\vec{u} là:",
        options = listOf("5", "7", "1", "\\sqrt{7}"),
        correctIndex = 0,
        solution = "Từ hệ số của t ta có \\vec{u} = (3; −4) ⇒ |\\vec{u}| = \\sqrt{3² + (−4)²} = \\sqrt{25} = 5."
    ),
    MathQuestion(
        id = "ox_8", topic = MathTopic.OXYZ, grade = 12, difficulty = 3,
        prompt = "Trong Oxyz, hai mặt phẳng x + my + 2z = 0 và 2x − y − z = 0 vuông góc khi m bằng:",
        options = listOf("0", "2", "−2", "1"),
        correctIndex = 0,
        solution = "Hai mặt phẳng vuông góc khi \\vec{n₁} ⋅ \\vec{n₂} = 0 ⇔ 1⋅2 + m⋅(−1) + 2⋅(−1) = 0 ⇔ −m = 0 ⇔ m = 0."
    ),

    // ===== DÃY SỐ & GIỚI HẠN (8 câu) =====
    MathQuestion(
        id = "ds_1", topic = MathTopic.DAY_SO, grade = 11, difficulty = 1,
        prompt = "Cho cấp số cộng (\\sub{u}{n}) có \\sub{u}{1} = 2 và công sai d = 3. Số hạng \\sub{u}{5} bằng:",
        options = listOf("14", "17", "11", "15"),
        correctIndex = 0,
        solution = "\\sub{u}{5} = \\sub{u}{1} + 4d = 2 + 4⋅3 = 14."
    ),
    MathQuestion(
        id = "ds_2", topic = MathTopic.DAY_SO, grade = 11, difficulty = 1,
        prompt = "Cho cấp số nhân (\\sub{u}{n}) có \\sub{u}{1} = 3 và công bội q = 2. Số hạng \\sub{u}{4} bằng:",
        options = listOf("24", "12", "48", "16"),
        correctIndex = 0,
        solution = "\\sub{u}{4} = \\sub{u}{1} ⋅ \\sup{q}{3} = 3 ⋅ 8 = 24."
    ),
    MathQuestion(
        id = "ds_3", topic = MathTopic.DAY_SO, grade = 11, difficulty = 1,
        prompt = "Giá trị của giới hạn \\lim{n → +∞} \\frac{3n + 1}{n − 2} bằng:",
        options = listOf("3", "1", "−\\frac{1}{2}", "0"),
        correctIndex = 0,
        solution = "Chia cả tử và mẫu cho n: \\lim{n → +∞} \\frac{3 + 1/n}{1 − 2/n} = \\frac{3}{1} = 3."
    ),
    MathQuestion(
        id = "ds_4", topic = MathTopic.DAY_SO, grade = 11, difficulty = 2,
        prompt = "Tổng 10 số hạng đầu của cấp số cộng có \\sub{u}{1} = 1 và \\sub{u}{10} = 19 bằng:",
        options = listOf("100", "190", "95", "110"),
        correctIndex = 0,
        solution = "\\sub{S}{10} = \\frac{10(u₁ + u₁₀)}{2} = \\frac{10(1 + 19)}{2} = 100."
    ),
    MathQuestion(
        id = "ds_5", topic = MathTopic.DAY_SO, grade = 11, difficulty = 2,
        prompt = "Giá trị của giới hạn \\lim{x → 2} \\frac{x² − 4}{x − 2} là:",
        options = listOf("4", "2", "0", "8"),
        correctIndex = 0,
        solution = "Phân tích \\frac{x² − 4}{x − 2} = x + 2 (với x ≠ 2). Khi x → 2 ta được 2 + 2 = 4."
    ),
    MathQuestion(
        id = "ds_6", topic = MathTopic.DAY_SO, grade = 11, difficulty = 2,
        prompt = "Tổng của cấp số nhân lùi vô hạn 1 + \\frac{1}{2} + \\frac{1}{4} + \\frac{1}{8} + ... bằng:",
        options = listOf("2", "\\frac{3}{2}", "4", "1"),
        correctIndex = 0,
        solution = "Với \\sub{u}{1} = 1, q = \\frac{1}{2} (|q| < 1): S = \\frac{u₁}{1 − q} = \\frac{1}{1 − 1/2} = 2."
    ),
    MathQuestion(
        id = "ds_7", topic = MathTopic.DAY_SO, grade = 11, difficulty = 2,
        prompt = "Giá trị của \\lim{n → +∞} \\frac{2n² + n}{5n² − 3} bằng:",
        options = listOf("\\frac{2}{5}", "2", "0", "−\\frac{1}{3}"),
        correctIndex = 0,
        solution = "Chia cả tử và mẫu cho \\sup{n}{2} ta thu được giới hạn bằng \\frac{2}{5}."
    ),
    MathQuestion(
        id = "ds_8", topic = MathTopic.DAY_SO, grade = 11, difficulty = 3,
        prompt = "Ba số x, 6, 18 theo thứ tự lập thành một cấp số nhân. Giá trị của x là:",
        options = listOf("2", "3", "−6", "1"),
        correctIndex = 0,
        solution = "Tính chất cấp số nhân: \\sup{6}{2} = x ⋅ 18 ⇔ 36 = 18x ⇔ x = 2."
    ),
)
