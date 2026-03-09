function greet() {
    var name = document.getElementById("nameInput").value;
    if (name === "") {
        name = "World";
    }
    fetch("/App/hello?name=" + encodeURIComponent(name))
        .then(function(response) { return response.text(); })
        .then(function(data) {
            document.getElementById("result").innerText = data;
        });
}
