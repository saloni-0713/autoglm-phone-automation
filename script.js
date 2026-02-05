function sendTask() {
  const task = document.getElementById("task").value;
  const resultDiv = document.getElementById("result");

  resultDiv.innerText = "Sending task...";

  fetch("http://127.0.0.1:5000/tasks", {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({ task: task })
  })
  .then(res => res.json())
  .then(data => {
    resultDiv.innerText = JSON.stringify(data, null, 2);
  })
  .catch(err => {
    resultDiv.innerText = "Error: " + err;
  });
}
