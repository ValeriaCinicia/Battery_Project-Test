document.addEventListener("DOMContentLoaded", function () {
  // === Header dinamico (se presente) ===
  let dynamicHeader = document.querySelector(".dynamic-header");
  if (dynamicHeader) {
    window.addEventListener("scroll", function () {
      if (window.scrollY > 100) {
        dynamicHeader.classList.add("visible");
      } else {
        dynamicHeader.classList.remove("visible");
      }
    });
  }
});


//PER GESTIRE TENDINA NELLA HOME//
function toggleDropdown(event) {
  event.preventDefault();      // Impedisce lo scroll in alto
  event.stopPropagation();     // Impedisce chiusure indesiderate

  const targetId = event.currentTarget.dataset.target;
  const dropdown = document.getElementById(targetId);
  const isVisible = dropdown.style.display === "block";

  // Chiude tutti gli altri dropdown
  document.querySelectorAll(".dropdown-content").forEach(el => el.style.display = "none");

  if (!isVisible) {
    dropdown.style.display = "block";
  }
}


 // Chiudi dropdown cliccando fuori
 window.addEventListener("click", function () {
   document.querySelectorAll(".dropdown-content").forEach(el => {
     el.style.display = "none";
   });
 });
 
 // Chiude tutti i dropdown aperti
 function closeAllDropdowns() {
   document.querySelectorAll(".dropdown-content").forEach(el => {
     el.style.display = "none";
   });
 }

 // Chiude al click fuori
 window.addEventListener("click", function () {
   closeAllDropdowns();
 });

 // Chiude al primo scroll
 window.addEventListener("scroll", function () {
   closeAllDropdowns();
 });

 //GESTISCE LO SCROLL DELLE CARD IN CATALOGO
 function Right(id) {
  const container = document.getElementById(id);
  if (container) {
    container.scrollBy({ left: 300, behavior: 'smooth' });
  }
}

function Left(id) {
  const container = document.getElementById(id);
  if (container) {
    container.scrollBy({ left: -300, behavior: 'smooth' });
  }
}




  