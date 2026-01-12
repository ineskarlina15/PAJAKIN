let slideIndex = 0;
showSlides();

function plusSlides(n) {showSlides(slideIndex += n);}

function showSlides(n) {
    let i;
    let slides = document.getElementsByClassName("slide");
    
    if (n !== undefined) {slideIndex = n;}
    if (slideIndex >= slides.length) {slideIndex = 0;}
    if (slideIndex < 0) {slideIndex = slides.length - 1;}
    for (i = 0; i < slides.length; i++) {slides[i].style.opacity = "0";}
    
    slides[slideIndex].style.opacity = "1";
}

setInterval(() => {slideIndex++;showSlides();}, 5000);