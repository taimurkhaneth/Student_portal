// Vertical Student ID Card - Controller Script

document.addEventListener('DOMContentLoaded', () => {
  // Elements
  const cardContainer = document.getElementById('cardContainer');
  const flipBtn = document.getElementById('flip-btn');
  const themeBtn = document.getElementById('theme-btn');
  const themePicker = document.getElementById('theme-picker');
  const closeThemeBtn = document.getElementById('close-theme-btn');
  const printBtn = document.getElementById('print-btn');
  const resetBtn = document.getElementById('resetBtn');

  // Input Elements
  const inputUniName = document.getElementById('inputUniName');
  const inputStudentName = document.getElementById('inputStudentName');
  const inputFatherName = document.getElementById('inputFatherName');
  const inputStudentPhone = document.getElementById('inputStudentPhone');
  const inputStudentId = document.getElementById('inputStudentId');
  const inputProgram = document.getElementById('inputProgram');
  const inputBlood = document.getElementById('inputBlood');
  const inputValidity = document.getElementById('inputValidity');
  const photoUpload = document.getElementById('photoUpload');

  // Display Elements
  const displayUniName = document.getElementById('displayUniName');
  const displayStudentName = document.getElementById('displayStudentName');
  const displayFatherName = document.getElementById('displayFatherName');
  const displayStudentPhone = document.getElementById('displayStudentPhone');
  const displayStudentId = document.getElementById('displayStudentId');
  const displayProgram = document.getElementById('displayProgram');
  const displayBlood = document.getElementById('displayBlood');
  const displayValidity = document.getElementById('displayValidity');
  const studentPhoto = document.getElementById('studentPhoto');
  const displayQrCode = document.getElementById('displayQrCode');
  const backStudentPhone = document.getElementById('backStudentPhone');

  // Flip Card Handler
  function toggleFlip() {
    cardContainer.classList.toggle('flipped');
  }

  flipBtn.addEventListener('click', toggleFlip);
  cardContainer.addEventListener('dblclick', toggleFlip);

  // Theme Picker Toggle
  themeBtn.addEventListener('click', () => {
    themePicker.classList.toggle('hidden');
  });

  closeThemeBtn.addEventListener('click', () => {
    themePicker.classList.add('hidden');
  });

  // Theme Chips Selection
  const themeChips = document.querySelectorAll('.theme-chip');
  themeChips.forEach(chip => {
    chip.addEventListener('click', () => {
      themeChips.forEach(c => c.classList.remove('active'));
      chip.classList.add('active');
      const theme = chip.getAttribute('data-theme');
      if (theme === 'ocean') {
        document.body.removeAttribute('data-theme');
      } else {
        document.body.setAttribute('data-theme', theme);
      }
    });
  });

  // Function to refresh QR code dynamically
  function updateQrCode() {
    const sName = encodeURIComponent(inputStudentName.value.trim() || 'Student');
    const sId = encodeURIComponent(inputStudentId.value.trim() || 'N/A');
    const fName = encodeURIComponent(inputFatherName.value.trim() || 'Father');
    const phone = encodeURIComponent(inputStudentPhone.value.trim() || 'N/A');
    const qrData = `STUDENT:${sName}|ID:${sId}|FATHER:${fName}|PHONE:${phone}`;
    displayQrCode.src = `https://api.qrserver.com/v1/create-qr-code/?size=120x120&data=${qrData}`;
  }

  // Real-time Inputs Sync
  function syncInputs() {
    if (displayUniName && inputUniName) displayUniName.textContent = inputUniName.value || 'SZABIST ISLAMABAD';
    displayStudentName.textContent = inputStudentName.value || 'Student Name';
    displayFatherName.textContent = inputFatherName.value || 'Father Name';
    displayStudentPhone.textContent = inputStudentPhone.value || 'N/A';
    if (backStudentPhone) backStudentPhone.textContent = inputStudentPhone.value || 'N/A';
    displayStudentId.textContent = inputStudentId.value || 'N/A';
    displayProgram.textContent = inputProgram.value || 'Student Program';
    displayBlood.textContent = inputBlood.value || 'N/A';
    displayValidity.textContent = inputValidity.value || 'N/A';

    updateQrCode();
  }

  // Attach event listeners to all input elements
  [
    inputUniName,
    inputStudentName,
    inputFatherName,
    inputStudentPhone,
    inputStudentId,
    inputProgram,
    inputBlood,
    inputValidity
  ].forEach(input => {
    if (input) {
      input.addEventListener('input', syncInputs);
      input.addEventListener('change', syncInputs);
    }
  });

  // Photo Upload Handler
  photoUpload.addEventListener('change', (e) => {
    const file = e.target.files[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = (event) => {
        studentPhoto.src = event.target.result;
      };
      reader.readAsDataURL(file);
    }
  });

  // Print Handler
  printBtn.addEventListener('click', () => {
    window.print();
  });

  // Reset Defaults
  resetBtn.addEventListener('click', () => {
    if (inputUniName) inputUniName.value = 'SZABIST ISLAMABAD';
    inputStudentName.value = 'Taimur Sultan';
    inputFatherName.value = 'Sultan Hussain Khan';
    inputStudentPhone.value = '03206666886';
    inputStudentId.value = 'SZABIST-2412-AI';
    inputProgram.value = 'BS AI (Artificial Intelligence)';
    inputBlood.value = 'B+';
    inputValidity.value = '09/2028';
    studentPhoto.src = 'student_photo.jpg';
    document.body.removeAttribute('data-theme');
    themeChips.forEach(c => c.classList.remove('active'));
    document.querySelector('.theme-chip[data-theme="ocean"]').classList.add('active');
    syncInputs();
  });
});
