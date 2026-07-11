<%@ page import="com.krupacare.model.Doctor, com.krupacare.model.RefCenter, com.krupacare.model.TestType, java.util.List, java.text.SimpleDateFormat, java.util.Date" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | New Order</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container">
    <div class="card">
        <h2>New Order</h2>
        <div class="info-box">A patient number is generated automatically once you save this order.</div>

        <form action="patient" method="post" id="orderForm">
            <input type="hidden" name="action" value="add">

            <fieldset>
                <legend>Patient details</legend>

                <div class="form-row">
                    <div style="max-width:110px;">
                        <label>Initial</label>
                        <select name="initial">
                            <option value="Mr.">Mr.</option>
                            <option value="Mrs.">Mrs.</option>
                            <option value="Miss.">Miss.</option>
                            <option value="Master">Master</option>
                            <option value="Baby">Baby</option>
                        </select>
                    </div>
                    <div style="flex:2;">
                        <label>Name</label>
                        <input type="text" name="name" required>
                    </div>
                    <div>
                        <label>Gender</label>
                        <select name="sex" required>
                            <option value="Male">Male</option>
                            <option value="Female">Female</option>
                            <option value="Other">Other</option>
                        </select>
                    </div>
                </div>

                <div class="form-row">
                    <div>
                        <label>Mobile</label>
                        <div style="display:flex;gap:6px;">
                            <span style="padding:11px 10px;background:#F3F4F6;border-radius:10px;font-size:13px;color:#6B7280;">+91</span>
                            <input type="tel" name="mobile" placeholder="10-digit mobile number">
                        </div>
                    </div>
                    <div>
                        <label>Email</label>
                        <input type="email" name="email">
                    </div>
                </div>

                <label>Age</label>
                <div class="inline-3">
                    <input type="number" name="ageYears" min="0" max="120" placeholder="Years">
                    <input type="number" name="ageMonths" min="0" max="11" placeholder="Months">
                    <input type="number" name="ageDays" min="0" max="30" placeholder="Days">
                </div>

                <label>Address</label>
                <textarea name="address" rows="2"></textarea>
            </fieldset>

            <fieldset>
                <legend>Test order details</legend>

                <div class="form-row">
                    <div>
                        <label>Registration type</label>
                        <select name="registrationType">
                            <option value="OP">OP (Out-patient)</option>
                            <option value="IP">IP (In-patient)</option>
                            <option value="Home Collection">Home Collection</option>
                        </select>
                    </div>
                    <div>
                        <label>Lab no.</label>
                        <input type="text" name="labNo" placeholder="Auto / manual lab number">
                    </div>
                    <div>
                        <label>Order date</label>
                        <input type="date" name="orderDate" id="orderDate">
                    </div>
                </div>

                <div class="form-row">
                    <div>
                        <label>Referred by</label>
                        <div class="test-picker">
                            <input type="text" id="doctorSearch" placeholder="Type to search a doctor, or leave blank for Self" autocomplete="off">
                            <div class="suggestion-box" id="doctorSuggestions"></div>
                        </div>
                        <input type="hidden" name="doctorId" id="doctorIdInput" value="0">
                    </div>
                    <div>
                        <label>Reference center</label>
                        <select name="refCenterId">
                            <option value="">Self / Walk-in</option>
                            <%
                                List<RefCenter> refCenters = (List<RefCenter>) request.getAttribute("refCenters");
                                if (refCenters != null) {
                                    for (RefCenter rc : refCenters) {
                            %>
                            <option value="<%= rc.getRefCenterId() %>"><%= rc.getName() %></option>
                            <%
                                    }
                                }
                            %>
                        </select>
                    </div>
                    <div>
                        <label>Insurance</label>
                        <select name="insurance">
                            <option value="">None</option>
                            <option value="CGHS">CGHS</option>
                            <option value="ESI">ESI</option>
                            <option value="Private Insurance">Private Insurance</option>
                        </select>
                    </div>
                </div>

                <label>Select tests <span id="totalPriceTag" style="float:right;color:#2563EB;font-weight:800;">Total price: Rs. 0.00</span></label>
                <div class="test-picker">
                    <input type="text" id="testSearch" placeholder="Type a test name, e.g. FBS, CBC, Thyroid, Cholesterol..." autocomplete="off">
                    <div class="suggestion-box" id="suggestionBox"></div>
                </div>
                <div class="selected-tests" id="selectedTestsContainer">
                    <p class="empty-selection" id="emptySelectionMsg">No tests selected yet. Search and click a test above to add it.</p>
                </div>

                <div class="form-row" style="margin-top:16px;">
                    <div>
                        <label>Provisional diagnosis</label>
                        <textarea name="provisionalDiagnosis" rows="2"></textarea>
                    </div>
                    <div>
                        <label>Notes</label>
                        <textarea name="notes" rows="2"></textarea>
                    </div>
                </div>

                <div class="form-row">
                    <div>
                        <label>Remark</label>
                        <select name="remark">
                            <option value="">None</option>
                            <option value="Routine">Routine</option>
                            <option value="Follow-up">Follow-up</option>
                            <option value="Urgent">Urgent</option>
                        </select>
                    </div>
                    <div>
                        <label>Payment mode</label>
                        <select name="paymentMode">
                            <option value="Cash">Cash</option>
                            <option value="Card">Card</option>
                            <option value="UPI">UPI</option>
                        </select>
                    </div>
                    <div>
                        <label>Bill status</label>
                        <select name="billStatus">
                            <option value="PAID">Paid</option>
                            <option value="DUE">Due</option>
                        </select>
                    </div>
                </div>

                <div class="checkbox-row">
                    <input type="checkbox" name="emergencyReport" id="emergencyReport">
                    <label for="emergencyReport">Emergency report</label>
                    <input type="checkbox" name="medicoLegalCase" id="mlc" style="margin-left:20px;">
                    <label for="mlc">Medico legal case</label>
                </div>

                <label style="margin-top:16px;">Sample collection</label>
                <div class="checkbox-row">
                    <input type="radio" name="collectionRadio" id="officeCollectionRadio" checked onclick="setCollection('office')">
                    <label for="officeCollectionRadio">Office collection</label>
                    <input type="radio" name="collectionRadio" id="homeCollectionRadio" style="margin-left:20px;" onclick="setCollection('home')">
                    <label for="homeCollectionRadio">Home collection</label>
                </div>
                <input type="hidden" name="officeCollection" id="officeCollectionHidden" value="1">
                <input type="hidden" name="homeCollection" id="homeCollectionHidden" value="">
            </fieldset>

            <button type="submit" class="btn">Save order and generate bill</button>
            <a href="patient" class="btn secondary">Cancel</a>
        </form>
    </div>
</div>

<script>
    document.getElementById("orderDate").value = new Date().toISOString().split("T")[0];

    function setCollection(which) {
        document.getElementById("officeCollectionHidden").value = which === "office" ? "1" : "";
        document.getElementById("homeCollectionHidden").value = which === "home" ? "1" : "";
    }

    // ---------- Referring doctor searchable single-select ----------
    var allDoctors = [
        { id: 0, name: "Self / Walk-in", specialization: "" }
        <%
            List<Doctor> doctors = (List<Doctor>) request.getAttribute("doctors");
            if (doctors != null) {
                for (Doctor d : doctors) {
        %>
        , { id: <%= d.getDoctorId() %>, name: "<%= d.getName().replace("\"", "\\\"") %>", specialization: "<%= d.getSpecialization() == null ? "" : d.getSpecialization().replace("\"", "\\\"") %>" }
        <%
                }
            }
        %>
    ];

    var doctorSearch = document.getElementById("doctorSearch");
    var doctorSuggestions = document.getElementById("doctorSuggestions");
    var doctorIdInput = document.getElementById("doctorIdInput");
    doctorSearch.value = "Self / Walk-in";

    doctorSearch.addEventListener("input", function () {
        var q = this.value.trim().toLowerCase();
        doctorSuggestions.innerHTML = "";
        if (q.length === 0) { doctorSuggestions.classList.remove("show"); return; }
        var matches = allDoctors.filter(function (d) { return d.name.toLowerCase().indexOf(q) !== -1; }).slice(0, 8);
        if (matches.length === 0) {
            doctorSuggestions.innerHTML = '<div class="suggestion-item"><span class="s-meta">No matching doctor</span></div>';
            doctorSuggestions.classList.add("show");
            return;
        }
        matches.forEach(function (d) {
            var item = document.createElement("div");
            item.className = "suggestion-item";
            item.innerHTML = '<span class="s-name">' + d.name + '</span><span class="s-meta">' + d.specialization + '</span>';
            item.addEventListener("click", function () {
                doctorSearch.value = d.name;
                doctorIdInput.value = d.id;
                doctorSuggestions.classList.remove("show");
            });
            doctorSuggestions.appendChild(item);
        });
        doctorSuggestions.classList.add("show");
    });

    document.addEventListener("click", function (e) {
        if (!e.target.closest || !e.target.closest("#doctorSearch") && !e.target.closest("#doctorSuggestions")) {
            doctorSuggestions.classList.remove("show");
        }
    });

    // ---------- Test multi-select with per-test value entry ----------
    var allTests = [
        <%
            List<TestType> tests = (List<TestType>) request.getAttribute("tests");
            if (tests != null) {
                for (int i = 0; i < tests.size(); i++) {
                    TestType t = tests.get(i);
        %>
        { id: <%= t.getTestId() %>, name: "<%= t.getTestName().replace("\"", "\\\"") %>",
          category: "<%= t.getCategory().replace("\"", "\\\"") %>", price: <%= t.getPrice() %> }<%= (i < tests.size() - 1) ? "," : "" %>
        <%
                }
            }
        %>
    ];

    var selectedTests = [];
    var searchInput = document.getElementById("testSearch");
    var suggestionBox = document.getElementById("suggestionBox");
    var selectedContainer = document.getElementById("selectedTestsContainer");
    var emptyMsg = document.getElementById("emptySelectionMsg");
    var totalPriceTag = document.getElementById("totalPriceTag");

    searchInput.addEventListener("input", function () {
        var query = this.value.trim().toLowerCase();
        suggestionBox.innerHTML = "";
        if (query.length === 0) { suggestionBox.classList.remove("show"); return; }
        var matches = allTests.filter(function (t) {
            var already = selectedTests.some(function (s) { return s.id === t.id; });
            return !already && t.name.toLowerCase().indexOf(query) !== -1;
        }).slice(0, 8);
        if (matches.length === 0) {
            suggestionBox.innerHTML = '<div class="suggestion-item"><span class="s-meta">No matching test found</span></div>';
            suggestionBox.classList.add("show");
            return;
        }
        matches.forEach(function (t) {
            var item = document.createElement("div");
            item.className = "suggestion-item";
            item.innerHTML = '<span class="s-name">' + t.name + '</span><span class="s-meta">' + t.category + ' &middot; Rs. ' + t.price + '</span>';
            item.addEventListener("click", function () {
                addTest(t.id);
                searchInput.value = "";
                suggestionBox.innerHTML = "";
                suggestionBox.classList.remove("show");
                searchInput.focus();
            });
            suggestionBox.appendChild(item);
        });
        suggestionBox.classList.add("show");
    });

    document.addEventListener("click", function (e) {
        if (!e.target.closest(".test-picker")) suggestionBox.classList.remove("show");
    });

    function addTest(testId) {
        var test = allTests.find(function (t) { return t.id === testId; });
        if (!test) return;
        if (selectedTests.some(function (s) { return s.id === testId; })) return;
        selectedTests.push({ id: test.id, name: test.name, category: test.category, price: test.price, value: "" });
        renderSelectedTests();
    }

    function removeTest(testId) {
        selectedTests = selectedTests.filter(function (s) { return s.id !== testId; });
        renderSelectedTests();
    }

    function updateValue(testId, val) {
        var item = selectedTests.find(function (s) { return s.id === testId; });
        if (item) item.value = val;
    }

    function renderSelectedTests() {
        selectedContainer.innerHTML = "";
        var total = 0;
        selectedTests.forEach(function (t) { total += t.price; });
        totalPriceTag.textContent = "Total price: Rs. " + total.toFixed(2);

        if (selectedTests.length === 0) {
            selectedContainer.appendChild(emptyMsg);
            return;
        }

        selectedTests.forEach(function (t) {
            var row = document.createElement("div");
            row.className = "selected-test-row";
            row.innerHTML =
                '<div class="st-info">' +
                    '<div class="st-name">' + t.name + '</div>' +
                    '<div class="st-meta">' + t.category + ' &middot; Rs. ' + t.price + '</div>' +
                '</div>' +
                '<div class="st-value">' +
                    '<input type="text" placeholder="Enter value / result" value="' + t.value + '">' +
                '</div>' +
                '<button type="button" class="st-remove" title="Remove">&times;</button>' +
                '<input type="hidden" name="testIds" value="' + t.id + '">' +
                '<input type="hidden" name="testValues" value="">';

            var valueInput = row.querySelector(".st-value input");
            var hiddenValueInput = row.querySelector('input[name="testValues"]');
            valueInput.addEventListener("input", function () {
                updateValue(t.id, this.value);
                hiddenValueInput.value = this.value;
            });
            row.querySelector(".st-remove").addEventListener("click", function () { removeTest(t.id); });
            selectedContainer.appendChild(row);
        });
    }
</script>
</body>
</html>
