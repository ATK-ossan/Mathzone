package com.example.data.questions

import com.example.data.model.MathQuestion
import com.example.data.model.MathTopic

internal val questionBankPart1: List<MathQuestion> = listOf(
    // ===== HÀM SỐ & ĐẠO HÀM (8 câu) =====
    MathQuestion(
        id = "hs_1", topic = MathTopic.HAM_SO, grade = 12, difficulty = 1,
        prompt = "Hàm số y = \\sup{x}{3} − 3\\sup{x}{2} + 2 đạt cực đại tại điểm nào?",
        options = listOf("x = 0", "x = 2", "x = 1", "x = −1"),
        correctIndex = 0,
        solution = "Ta có y' = 3\\sup{x}{2} − 6x = 0 ⇔ x = 0 hoặc x = 2. Vì y'' = 6x − 6 nên y''(0) = −6 < 0 ⇒ đạt cực đại tại x = 0."
    ),
    MathQuestion(
        id = "hs_2", topic = MathTopic.HAM_SO, grade = 12, difficulty = 1,
        prompt = "Tiệm cận ngang của đồ thị hàm số y = \\frac{2x − 1}{x + 3} là đường thẳng:",
        options = listOf("y = 2", "x = −3", "y = −\\frac{1}{3}", "y = \\frac{1}{2}"),
        correctIndex = 0,
        solution = "Ta có \\lim{x → ±∞} \\frac{2x − 1}{x + 3} = \\frac{2}{1} = 2. Vậy tiệm cận ngang là y = 2."
    ),
    MathQuestion(
        id = "hs_3", topic = MathTopic.HAM_SO, grade = 11, difficulty = 1,
        prompt = "Đạo hàm của hàm số f(x) = \\sup{x}{4} − 2\\sup{x}{2} + 5 tại x = 1 là:",
        options = listOf("0", "2", "4", "−2"),
        correctIndex = 0,
        solution = "Ta có f'(x) = 4\\sup{x}{3} − 4x ⇒ f'(1) = 4 − 4 = 0."
    ),
    MathQuestion(
        id = "hs_4", topic = MathTopic.HAM_SO, grade = 12, difficulty = 2,
        prompt = "Giá trị lớn nhất của hàm số y = \\sup{x}{3} − 3x trên đoạn [−2; 2] bằng:",
        options = listOf("2", "−2", "4", "0"),
        correctIndex = 0,
        solution = "y' = 3\\sup{x}{2} − 3 = 0 ⇔ x = ±1. Tính giá trị: y(−2) = −2, y(−1) = 2, y(1) = −2, y(2) = 2. Vậy GTLN bằng 2."
    ),
    MathQuestion(
        id = "hs_5", topic = MathTopic.HAM_SO, grade = 12, difficulty = 2,
        prompt = "Hàm số y = \\frac{x + 1}{x − 2} đơn điệu như thế nào trên tập xác định?",
        options = listOf(
            "Nghịch biến trên (−∞; 2) và (2; +∞)",
            "Đồng biến trên ℝ \\ {2}",
            "Đồng biến trên (−∞; 2)",
            "Nghịch biến trên ℝ"
        ),
        correctIndex = 0,
        solution = "y' = \\frac{1⋅(−2) − 1⋅1}{(x − 2)²} = \\frac{−3}{(x − 2)²} < 0 với mọi x ≠ 2. Vậy hàm nghịch biến trên từng khoảng (−∞; 2) và (2; +∞)."
    ),
    MathQuestion(
        id = "hs_6", topic = MathTopic.HAM_SO, grade = 11, difficulty = 2,
        prompt = "Hệ số góc tiếp tuyến của đồ thị y = \\sup{x}{3} − 2x + 1 tại điểm có hoành độ \\sub{x}{0} = 2 là:",
        options = listOf("10", "12", "5", "8"),
        correctIndex = 0,
        solution = "y' = 3\\sup{x}{2} − 2 ⇒ k = y'(2) = 3⋅4 − 2 = 10."
    ),
    MathQuestion(
        id = "hs_7", topic = MathTopic.HAM_SO, grade = 10, difficulty = 1,
        prompt = "Tọa độ đỉnh của parabol y = \\sup{x}{2} − 4x + 3 là:",
        options = listOf("I(2; −1)", "I(−2; 15)", "I(2; 3)", "I(4; 3)"),
        correctIndex = 0,
        solution = "Hoành độ đỉnh x = −\\frac{b}{2a} = \\frac{4}{2} = 2. Tung độ y = \\sup{2}{2} − 4⋅2 + 3 = −1. Vậy đỉnh I(2; −1)."
    ),
    MathQuestion(
        id = "hs_8", topic = MathTopic.HAM_SO, grade = 12, difficulty = 3,
        prompt = "Số điểm cực trị của hàm số y = \\sup{x}{4} − 2\\sup{x}{2} − 3 là:",
        options = listOf("3", "1", "2", "0"),
        correctIndex = 0,
        solution = "y' = 4\\sup{x}{3} − 4x = 4x(\\sup{x}{2} − 1) = 0 có 3 nghiệm đơn phân biệt x = 0, ±1 ⇒ có 3 điểm cực trị."
    ),

    // ===== MŨ & LOGARIT (8 câu) =====
    MathQuestion(
        id = "lm_1", topic = MathTopic.LOG_MU, grade = 11, difficulty = 1,
        prompt = "Nghiệm của phương trình \\sup{2}{x − 1} = 8 là:",
        options = listOf("x = 4", "x = 3", "x = 2", "x = 5"),
        correctIndex = 0,
        solution = "\\sup{2}{x − 1} = \\sup{2}{3} ⇔ x − 1 = 3 ⇔ x = 4."
    ),
    MathQuestion(
        id = "lm_2", topic = MathTopic.LOG_MU, grade = 11, difficulty = 1,
        prompt = "Giá trị của biểu thức \\log{2} 8 + \\log{3} 27 bằng:",
        options = listOf("6", "5", "9", "7"),
        correctIndex = 0,
        solution = "\\log{2} \\sup{2}{3} + \\log{3} \\sup{3}{3} = 3 + 3 = 6."
    ),
    MathQuestion(
        id = "lm_3", topic = MathTopic.LOG_MU, grade = 11, difficulty = 1,
        prompt = "Tập xác định của hàm số y = \\log{2}(x − 3) là:",
        options = listOf("(3; +∞)", "[3; +∞)", "ℝ \\ {3}", "(0; +∞)"),
        correctIndex = 0,
        solution = "Điều kiện xác định là biểu thức trong logarit dương: x − 3 > 0 ⇔ x > 3."
    ),
    MathQuestion(
        id = "lm_4", topic = MathTopic.LOG_MU, grade = 12, difficulty = 2,
        prompt = "Nghiệm của phương trình \\log{3}(2x − 1) = 2 là:",
        options = listOf("x = 5", "x = 4", "x = \\frac{7}{2}", "x = 10"),
        correctIndex = 0,
        solution = "Điều kiện x > \\frac{1}{2}. Ta có 2x − 1 = \\sup{3}{2} = 9 ⇔ 2x = 10 ⇔ x = 5 (thỏa mãn)."
    ),
    MathQuestion(
        id = "lm_5", topic = MathTopic.LOG_MU, grade = 12, difficulty = 2,
        prompt = "Tập nghiệm của bất phương trình (\\frac{1}{2})\\pow{x} > 4 là:",
        options = listOf("(−∞; −2)", "(−2; +∞)", "(2; +∞)", "(−∞; 2)"),
        correctIndex = 0,
        solution = "\\sup{2}{−x} > \\sup{2}{2} ⇔ −x > 2 ⇔ x < −2. Vậy tập nghiệm là (−∞; −2)."
    ),
    MathQuestion(
        id = "lm_6", topic = MathTopic.LOG_MU, grade = 11, difficulty = 2,
        prompt = "Với a > 0, a ≠ 1, giá trị của \\log{a²}(\\sup{a}{6}) bằng:",
        options = listOf("3", "12", "\\frac{1}{3}", "4"),
        correctIndex = 0,
        solution = "Áp dụng công thức đổi cơ số: \\log{a²}(\\sup{a}{6}) = \\frac{6}{2}⋅\\log{a} a = 3."
    ),
    MathQuestion(
        id = "lm_7", topic = MathTopic.LOG_MU, grade = 12, difficulty = 2,
        prompt = "Đạo hàm của hàm số y = \\sup{e}{2x} là:",
        options = listOf("2\\sup{e}{2x}", "\\sup{e}{2x}", "2x⋅\\sup{e}{2x − 1}", "\\frac{1}{2}\\sup{e}{2x}"),
        correctIndex = 0,
        solution = "Áp dụng công thức (\\sup{e}{u})' = u'⋅\\sup{e}{u} với u = 2x ta được y' = 2\\sup{e}{2x}."
    ),
    MathQuestion(
        id = "lm_8", topic = MathTopic.LOG_MU, grade = 12, difficulty = 3,
        prompt = "Tổng các nghiệm của phương trình \\sup{4}{x} − 5⋅\\sup{2}{x} + 4 = 0 bằng:",
        options = listOf("2", "5", "4", "3"),
        correctIndex = 0,
        solution = "Đặt t = \\sup{2}{x} > 0 ⇒ \\sup{t}{2} − 5t + 4 = 0 ⇔ t = 1 hoặc t = 4 ⇒ x = 0 hoặc x = 2. Tổng bằng 0 + 2 = 2."
    ),

    // ===== NGUYÊN HÀM & TÍCH PHÂN (8 câu) =====
    MathQuestion(
        id = "tp_1", topic = MathTopic.TICH_PHAN, grade = 12, difficulty = 1,
        prompt = "Giá trị của tích phân \\int{0}{2} 3\\sup{x}{2} dx bằng:",
        options = listOf("8", "6", "12", "4"),
        correctIndex = 0,
        solution = "Nguyên hàm của 3\\sup{x}{2} là \\sup{x}{3}. Thay cận: \\sup{2}{3} − \\sup{0}{3} = 8."
    ),
    MathQuestion(
        id = "tp_2", topic = MathTopic.TICH_PHAN, grade = 12, difficulty = 1,
        prompt = "Họ tất cả các nguyên hàm của hàm số f(x) = 2x + 1 là:",
        options = listOf("\\sup{x}{2} + x + C", "2\\sup{x}{2} + x + C", "\\sup{x}{2} + C", "2 + C"),
        correctIndex = 0,
        solution = "Ta có ∫(2x + 1) dx = \\sup{x}{2} + x + C."
    ),
    MathQuestion(
        id = "tp_3", topic = MathTopic.TICH_PHAN, grade = 12, difficulty = 1,
        prompt = "Giá trị của tích phân \\int{0}{π/2} cos x dx là:",
        options = listOf("1", "0", "−1", "\\frac{π}{2}"),
        correctIndex = 0,
        solution = "\\int{0}{π/2} cos x dx = sin(\\frac{π}{2}) − sin 0 = 1 − 0 = 1."
    ),
    MathQuestion(
        id = "tp_4", topic = MathTopic.TICH_PHAN, grade = 12, difficulty = 2,
        prompt = "Nếu \\int{1}{3} f(x) dx = 4 và \\int{3}{5} f(x) dx = −1 thì \\int{1}{5} f(x) dx bằng:",
        options = listOf("3", "5", "−4", "−3"),
        correctIndex = 0,
        solution = "Theo tính chất cộng đoạn: \\int{1}{5} f(x) dx = \\int{1}{3} f(x) dx + \\int{3}{5} f(x) dx = 4 + (−1) = 3."
    ),
    MathQuestion(
        id = "tp_5", topic = MathTopic.TICH_PHAN, grade = 12, difficulty = 2,
        prompt = "Giá trị của tích phân \\int{0}{1} \\sup{e}{x} dx bằng:",
        options = listOf("e − 1", "e", "e + 1", "1"),
        correctIndex = 0,
        solution = "\\int{0}{1} \\sup{e}{x} dx = \\sup{e}{1} − \\sup{e}{0} = e − 1."
    ),
    MathQuestion(
        id = "tp_6", topic = MathTopic.TICH_PHAN, grade = 12, difficulty = 2,
        prompt = "Diện tích hình phẳng giới hạn bởi y = \\sup{x}{2}, trục hoành và x = 0, x = 3 là:",
        options = listOf("9", "27", "3", "6"),
        correctIndex = 0,
        solution = "S = \\int{0}{3} \\sup{x}{2} dx = \\frac{3³}{3} − 0 = 9."
    ),
    MathQuestion(
        id = "tp_7", topic = MathTopic.TICH_PHAN, grade = 12, difficulty = 3,
        prompt = "Giá trị của tích phân \\int{1}{e} \\frac{1}{x} dx bằng:",
        options = listOf("1", "e", "0", "e − 1"),
        correctIndex = 0,
        solution = "\\int{1}{e} \\frac{1}{x} dx = ln|e| − ln|1| = 1 − 0 = 1."
    ),
    MathQuestion(
        id = "tp_8", topic = MathTopic.TICH_PHAN, grade = 12, difficulty = 3,
        prompt = "Thể tích khối tròn xoay khi quay hình giới hạn bởi y = \\sqrt{x}, y = 0, x = 0, x = 4 quanh Ox là:",
        options = listOf("8π", "4π", "16π", "2π"),
        correctIndex = 0,
        solution = "V = π\\int{0}{4} (\\sqrt{x})² dx = π\\int{0}{4} x dx = π⋅\\frac{4²}{2} = 8π."
    ),

    // ===== LƯỢNG GIÁC (8 câu) =====
    MathQuestion(
        id = "lg_1", topic = MathTopic.LUONG_GIAC, grade = 11, difficulty = 1,
        prompt = "Giá trị của sin \\frac{π}{6} + cos \\frac{π}{3} bằng:",
        options = listOf("1", "\\sqrt{3}", "\\frac{1}{2}", "\\sqrt{2}"),
        correctIndex = 0,
        solution = "sin \\frac{π}{6} = \\frac{1}{2} và cos \\frac{π}{3} = \\frac{1}{2} ⇒ tổng bằng 1."
    ),
    MathQuestion(
        id = "lg_2", topic = MathTopic.LUONG_GIAC, grade = 11, difficulty = 1,
        prompt = "Chu kì tuần hoàn của hàm số y = sin 2x là:",
        options = listOf("π", "2π", "\\frac{π}{2}", "4π"),
        correctIndex = 0,
        solution = "Chu kì của y = sin(ax) là T = \\frac{2π}{|a|} = \\frac{2π}{2} = π."
    ),
    MathQuestion(
        id = "lg_3", topic = MathTopic.LUONG_GIAC, grade = 10, difficulty = 1,
        prompt = "Trong tam giác ABC có a = 3, b = 4, góc C = 60°. Độ dài cạnh c là:",
        options = listOf("\\sqrt{13}", "5", "\\sqrt{37}", "\\sqrt{7}"),
        correctIndex = 0,
        solution = "Định lí cosin: \\sup{c}{2} = \\sup{3}{2} + \\sup{4}{2} − 2⋅3⋅4⋅cos 60° = 9 + 16 − 12 = 13 ⇒ c = \\sqrt{13}."
    ),
    MathQuestion(
        id = "lg_4", topic = MathTopic.LUONG_GIAC, grade = 11, difficulty = 2,
        prompt = "Tập giá trị của hàm số y = 3cos x − 1 là:",
        options = listOf("[−4; 2]", "[−3; 3]", "[−2; 4]", "[−1; 3]"),
        correctIndex = 0,
        solution = "Vì −1 ≤ cos x ≤ 1 ⇒ −3 ≤ 3cos x ≤ 3 ⇒ −4 ≤ 3cos x − 1 ≤ 2."
    ),
    MathQuestion(
        id = "lg_5", topic = MathTopic.LUONG_GIAC, grade = 11, difficulty = 2,
        prompt = "Nếu sin x = \\frac{3}{5} và \\frac{π}{2} < x < π thì cos x bằng:",
        options = listOf("−\\frac{4}{5}", "\\frac{4}{5}", "−\\frac{3}{5}", "\\frac{2}{5}"),
        correctIndex = 0,
        solution = "\\sup{cos}{2} x = 1 − (\\frac{3}{5})² = \\frac{16}{25}. Do x ∈ (\\frac{π}{2}; π) nên cos x < 0 ⇒ cos x = −\\frac{4}{5}."
    ),
    MathQuestion(
        id = "lg_6", topic = MathTopic.LUONG_GIAC, grade = 11, difficulty = 2,
        prompt = "Số nghiệm của phương trình sin x = \\frac{1}{2} trên đoạn [0; 2π] là:",
        options = listOf("2", "1", "3", "4"),
        correctIndex = 0,
        solution = "Trên [0; 2π], phương trình có đúng 2 nghiệm là x = \\frac{π}{6} và x = \\frac{5π}{6}."
    ),
    MathQuestion(
        id = "lg_7", topic = MathTopic.LUONG_GIAC, grade = 11, difficulty = 2,
        prompt = "Giá trị của cos 2x khi sin x = \\frac{1}{3} bằng:",
        options = listOf("\\frac{7}{9}", "\\frac{8}{9}", "−\\frac{7}{9}", "\\frac{1}{9}"),
        correctIndex = 0,
        solution = "cos 2x = 1 − 2\\sup{sin}{2} x = 1 − 2⋅\\frac{1}{9} = \\frac{7}{9}."
    ),
    MathQuestion(
        id = "lg_8", topic = MathTopic.LUONG_GIAC, grade = 11, difficulty = 3,
        prompt = "Rút gọn biểu thức sin(\\frac{π}{2} − x) ⋅ tan x (khi cos x ≠ 0) ta được:",
        options = listOf("sin x", "cos x", "cot x", "−sin x"),
        correctIndex = 0,
        solution = "Ta có sin(\\frac{π}{2} − x) = cos x. Nhân với tan x = \\frac{sin x}{cos x} ta thu được sin x."
    ),
)
